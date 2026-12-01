package br.ulbra.cantina;

import br.ulbra.cantina.web.ServidorCantina;

public class Main {
    public static void main(String[] args) throws Exception {
        int porta = Integer.getInteger("port", 8080);
        ServidorCantina servidor = new ServidorCantina(porta);
        servidor.iniciar();
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::close));
        System.out.println("CantinaQA pronta: http://127.0.0.1:" + servidor.getPorta());
        System.out.println("API: http://127.0.0.1:" + servidor.getPorta() + "/api/produtos");
        System.out.println("Encerre com Ctrl+C. Dados ficam apenas em memoria.");
    }
}
