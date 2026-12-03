package app;

import dao.BancoDadosException;
import dao.CriadorBanco;

public class Main {

    public static void main(String[] args) {
        try {
            CriadorBanco.criarTabelas();
        } catch (BancoDadosException e) {
            System.out.println(e.getMessage());
            System.out.println("Verifique se o MySQL está rodando em localhost:3306.");
            return;
        }
        new Menu().iniciar();
    }
}
