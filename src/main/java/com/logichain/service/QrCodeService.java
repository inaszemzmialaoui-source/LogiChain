package com.logichain.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import jakarta.enterprise.context.ApplicationScoped;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.regex.Pattern;

@ApplicationScoped
public class QrCodeService {

    private static final Pattern NUMERO_VALIDE = Pattern.compile("[A-Za-z0-9._-]{1,50}");
    private static final int TAILLE_MIN = 120;
    private static final int TAILLE_MAX = 600;

    public static boolean numeroValide(String numero) {
        return numero != null && NUMERO_VALIDE.matcher(numero).matches();
    }

    /** Adresse que le QR code encodera : la page de scan du lot. */
    public String urlDuLot(String baseUrl, String numero) {
        return baseUrl + "/lots/scan?numero=" + URLEncoder.encode(numero, StandardCharsets.UTF_8);
    }

    public byte[] png(String contenu, int taille) {
        int t = Math.max(TAILLE_MIN, Math.min(TAILLE_MAX, taille));
        Map<EncodeHintType, Object> options = new EnumMap<>(EncodeHintType.class);
        options.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);   // lisible même si l'étiquette est un peu abîmée
        options.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        options.put(EncodeHintType.MARGIN, 2);
        try {
            BitMatrix matrice = new QRCodeWriter().encode(contenu, BarcodeFormat.QR_CODE, t, t, options);
            BufferedImage image = new BufferedImage(matrice.getWidth(), matrice.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int x = 0; x < matrice.getWidth(); x++) {
                for (int y = 0; y < matrice.getHeight(); y++) {
                    image.setRGB(x, y, matrice.get(x, y) ? 0x000000 : 0xFFFFFF);
                }
            }
            ByteArrayOutputStream sortie = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", sortie);
            return sortie.toByteArray();
        } catch (WriterException | IOException e) {
            throw new IllegalStateException("Génération du QR code impossible.", e);
        }
    }
}