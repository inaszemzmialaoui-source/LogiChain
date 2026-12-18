package com.logichain.testutil;

import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

/** Session HTTP en mémoire. Comme une vraie session, toute lecture après invalidate() lève IllegalStateException. */
public class FausseSession implements HttpSession {

    private final Map<String, Object> attributs = new HashMap<>();
    private final String id;
    private boolean invalidee;
    public int delaiInactivite;

    public FausseSession(String id) { this.id = id; }

    private void verifier() { if (invalidee) throw new IllegalStateException("session invalidée"); }

    @Override public Object getAttribute(String name) { verifier(); return attributs.get(name); }
    @Override public void setAttribute(String name, Object value) { verifier(); attributs.put(name, value); }
    @Override public void removeAttribute(String name) { verifier(); attributs.remove(name); }
    @Override public void invalidate() { verifier(); invalidee = true; attributs.clear(); }
    @Override public void setMaxInactiveInterval(int interval) { verifier(); delaiInactivite = interval; }
    @Override public String getId() { return id; }

    public boolean estInvalidee() { return invalidee; }
}
