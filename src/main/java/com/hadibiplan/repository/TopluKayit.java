package com.hadibiplan.repository;

import com.hadibiplan.exception.VeriKayitException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;
import static java.nio.file.StandardCopyOption.*;

/** Tek uygulama örneğinde, altı metin dosyasının işlem öncesi kopyasını yönetir. */
final class TopluKayit {
    private final Path dizin;
    private final Path yedek;
    private final Path isaret;
    private final List<String> dosyalar;

    /** Yedek ve işlem işaretini veri dosyalarıyla aynı birimde tutar. */
    TopluKayit(String yol, List<String> dosyalar) {
        dizin = Path.of(yol);
        yedek = dizin.resolve("onceki-kayit.zip");
        isaret = dizin.resolve(".kayit-suruyor");
        this.dosyalar = List.copyOf(dosyalar);
    }

    /** Eksik dosya ile boş dosyayı ayırır. Yedek tamamlanmadan canlı dosyalara dokunulmaz. */
    private void yedekle() throws IOException {
        Files.createDirectories(dizin);
        Path gecici = Files.createTempFile(dizin, "yedek-", ".tmp");
        try {
            try (var zip = new ZipOutputStream(Files.newOutputStream(gecici))) {
                for (String ad : dosyalar) {
                    Path kaynak = dizin.resolve(ad);
                    boolean eksik = Files.notExists(kaynak);
                    zip.putNextEntry(new ZipEntry(eksik ? ad + ".yok" : ad));
                    if (!eksik) Files.copy(kaynak, zip);
                    zip.closeEntry();
                }
            }
            Files.move(gecici, yedek, ATOMIC_MOVE, REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(gecici);
        }
    }

    /** İşaret yalnızca tüm yazmalar tamamlandığında kaldırılır. */
    void kaydet(Runnable yaz) {
        try {
            if (!Files.notExists(isaret)) throw new IOException("Önce yarım kalan kayıt kurtarılmalı.");
            yedekle();
            Files.createFile(isaret);
            yaz.run();
            Files.delete(isaret);
        } catch (IOException e) {
            throw new VeriKayitException("toplu kayıt", e);
        }
    }

    /** Sadece bilinen adları geri yükler. Kesilirse aynı işlem sonraki açılışta tekrarlanır. */
    void kurtar() {
        if (Files.notExists(isaret)) return;
        try (var zip = new ZipInputStream(Files.newInputStream(yedek))) {
            for (String ad : dosyalar) {
                var girdi = zip.getNextEntry();
                if (girdi == null) throw new IOException("Eksik yedek: " + ad);
                Path hedef = dizin.resolve(ad);
                if (girdi.getName().equals(ad + ".yok")) {
                    Files.deleteIfExists(hedef);
                } else if (girdi.getName().equals(ad)) {
                    Path gecici = Files.createTempFile(dizin, "kurtar-", ".tmp");
                    try {
                        Files.copy(zip, gecici, REPLACE_EXISTING);
                        Files.move(gecici, hedef, ATOMIC_MOVE, REPLACE_EXISTING);
                    } finally {
                        Files.deleteIfExists(gecici);
                    }
                } else {
                    throw new IOException("Beklenmeyen yedek girdisi: " + ad);
                }
                zip.closeEntry();
            }
            Files.delete(isaret);
        } catch (IOException e) {
            throw new VeriKayitException("kayıt kurtarma", e);
        }
    }
}