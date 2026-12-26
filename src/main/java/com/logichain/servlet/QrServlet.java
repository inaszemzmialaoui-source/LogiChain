package com.logichain.servlet;

import com.logichain.service.QrCodeService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/lots/qr")
public class QrServlet extends HttpServlet {

    @Inject
    private QrCodeService qrCodeService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("acteurConnecte") == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        String numero = req.getParameter("numero");
        if (!QrCodeService.numeroValide(numero)) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Numéro de lot invalide.");
            return;
        }
        byte[] png = qrCodeService.png(qrCodeService.urlDuLot(baseUrl(req), numero), tailleDemandee(req));
        resp.setContentType("image/png");
        resp.setHeader("Cache-Control", "private, max-age=3600");
        resp.setContentLength(png.length);
        resp.getOutputStream().write(png);
    }

    /** Priorité à l'adresse configurée (-Dlogichain.baseUrl) : celle que le téléphone peut atteindre. */
    private static String baseUrl(HttpServletRequest req) {
        String configuree = System.getProperty("logichain.baseUrl");
        if (configuree != null && !configuree.isBlank()) {
            return configuree.replaceAll("/+$", "");
        }
                String proto = req.getHeader("X-Forwarded-Proto");
        String scheme = (proto != null && !proto.isBlank()) ? proto.split(",")[0].trim() : req.getScheme();
        String hostHeader = req.getHeader("X-Forwarded-Host");
        String host = (hostHeader != null && !hostHeader.isBlank()) ? hostHeader.split(",")[0].trim() : req.getServerName();
        int port = req.getServerPort();
        boolean portStandard = ("http".equalsIgnoreCase(scheme) && port == 80) || ("https".equalsIgnoreCase(scheme) && port == 443) || host.contains(":");
        String portPart = (hostHeader == null && !portStandard) ? (":" + port) : "";
        return scheme + "://" + host + portPart + req.getContextPath();
    }

    private static int tailleDemandee(HttpServletRequest req) {
        try {
            return Integer.parseInt(req.getParameter("taille"));
        } catch (NumberFormatException e) {
            return 240;
        }
    }
}