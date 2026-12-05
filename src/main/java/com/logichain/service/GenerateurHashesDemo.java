
package com.logichain.service;

public class GenerateurHashesDemo {

    public static void main(String[] args) {

        String motDePasse = "demo";

        for (int i = 1; i <= 5; i++) {

            String hash = PasswordUtil.hash(
                    motDePasse.toCharArray()
            );

            System.out.println(
                    "Compte " + i + " : " + hash
            );
        }
    }
}
