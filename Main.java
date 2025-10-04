import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            // Lê todo o conteúdo do arquivo em uma única string
            Scanner scanner = new Scanner(new File("entrada.txt"));
            scanner.useDelimiter("\\Z"); // lê até o final do arquivo
            String programa = scanner.next();
            scanner.close();

            // Cria o léxico e executa o parser
            Lexico lexico = new Lexico(programa);
            Sintatico sintatico = new Sintatico();
            Semantico semantico = new Semantico();
            sintatico.parse(lexico, semantico);

        } 
        catch (LexicalError e) {
            System.out.println("Erro léxico: " + e.getMessage());
        } 
        catch (SyntacticError e) {
            System.out.println("Erro sintático: " + e.getMessage());
        } 
        catch (SemanticError e) {
            System.out.println("Erro semântico: " + e.getMessage());
        } 
        catch (Exception e) {
            System.out.println("Erro inesperado: " + e.getMessage());
        }
    }
}