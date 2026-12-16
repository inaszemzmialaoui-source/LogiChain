package com.logichain.service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.*;

class QrCodeServiceTest {

    private final QrCodeService service = new QrCodeService();

    @Test
    void leQrCodeRelu_contientLAdresseAttendue() throws Exception {
        String url = service.urlDuLot("http://192.168.1.20:8080/logichain", "LOT-PF-203");
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(service.png(url, 300)));

        Result lu = new MultiFormatReader().decode(
                new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(image))));

        assertEquals("http://192.168.1.20:8080/logichain/lots/scan?numero=LOT-PF-203", lu.getText());
    }

    @Test
    void numeroValide_accepteLesNumerosUsuels() {
        assertTrue(QrCodeService.numeroValide("LOT-PF-203"));
        assertTrue(QrCodeService.numeroValide("F-21"));
        assertTrue(QrCodeService.numeroValide("L_100.2"));
    }

    @Test
    void numeroValide_refuseLesValeursDangereusesOuVides() {
        assertFalse(QrCodeService.numeroValide(null));
        assertFalse(QrCodeService.numeroValide(""));
        assertFalse(QrCodeService.numeroValide("LOT 1"));
        assertFalse(QrCodeService.numeroValide("../etc/passwd"));
        assertFalse(QrCodeService.numeroValide("A".repeat(51)));
    }
}