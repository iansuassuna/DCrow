import servidores.*;

public class Main {
    public static void main(String[] args) {
        ServidorDedicado servidorDedicado = new ServidorDedicado("Intel Xeon E5-2670", 70, 5, 64, 50, 1000, "FREE", "Linux", 32, 8);
        System.out.println("Servidor Dedicado:");
        System.out.println("CPU: " + servidorDedicado.getModeloCpu());
        System.out.println("Uso da CPU: " + servidorDedicado.getUsoCpu() + "%");
        System.out.println("Memória: " + servidorDedicado.getMemoriaRAMGB() + "GB");
        System.out.println("Valor da Memória: " + servidorDedicado.getUsoMemoriaRAM() + "GB");
        System.out.println("Uso da Memória: " + servidorDedicado.getUsoMemoria() + "%");
        System.out.println("Armazenamento: " + servidorDedicado.getArmazenamentoGB() + "GB");
        System.out.println("Valor do Armazenamento: " + servidorDedicado.getUsoArmazenamento() + "GB");
        System.out.println("Uso do Armazenamento: " + servidorDedicado.getUsoArmazenamento() + "%");
        System.out.println("Sistema Operacional: " + servidorDedicado.getSistemaOperacional());
        System.out.println("Status: " + servidorDedicado.getStatus());


    }
}
