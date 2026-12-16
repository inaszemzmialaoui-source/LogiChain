package com.logichain.servlet;

import com.logichain.service.LotService;
import com.logichain.service.QrCodeService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/lots/scan")
public class ScanServlet extends HttpServlet {

    @Inject
    private LotService lotService;   // partie A

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String numero = extraireNumero(req.getParameter("numero"));
        if (numero == null) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Numéro de lot invalide.");
            return;
        }
        Long lotId = lotService.idParNumero(numero);   // contrat à demander à A
        if (lotId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Lot introuvable.");
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/lots/historique?lotId=" + lotId);   // page de A : paramètre à confirmer
    }

    /**
     * Accepte un numéro seul ou l'adresse complète : un lecteur USB « tape » ce que contient le QR,
     * donc l'adresse entière.
     */
    static String extraireNumero(String saisie) {
        if (saisie == null) return null;
        String s = saisie.trim();
        int i = s.indexOf("numero=");
        if (s.startsWith("http") && i >= 0) {
            s = s.substring(i + "numero=".length());
            int fin = s.indexOf('&');
            if (fin >= 0) s = s.substring(0, fin);
            s = URLDecoder.decode(s, StandardCharsets.UTF_8);
        }
        return QrCodeService.numeroValide(s) ? s : null;
    }
}