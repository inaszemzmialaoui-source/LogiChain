
package com.logichain.service;

import java.util.Scanner;

public class GenerateurHashesDemo {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        System.out.print("Mot de passe des comptes de démonstration : ");
        String motDePasse = scanner.nextLine();

        for (int i = 1; i <= 5; i++) {

            String hash = PasswordUtil.hash(
                    motDePasse.toCharArray()
            );

            System.out.println("Compte " + i + " : " + hash);
        }
    }
}
