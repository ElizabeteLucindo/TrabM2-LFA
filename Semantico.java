import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class Semantico implements Constants {

    private Map<String, Integer> variaveis = new HashMap<>();
    private Stack<Integer> pilhaNumeros = new Stack<>();
    private Stack<Character> pilhaOperador = new Stack<>();
    private String variavelAtual;

    public void executeAction(int action, Token token) throws SemanticError {
        switch (action) {

            case 1: // captura nome da variável (atribuicao)
                variavelAtual = token.getLexeme().toLowerCase();
                System.out.println(">>> Variável a atribuir: " + variavelAtual);
                break;

            case 2: // imprimir
                while (!pilhaOperador.isEmpty()) aplicarOperador();
                if (pilhaNumeros.isEmpty())
                    throw new SemanticError("Nada para imprimir.", token.getPosition());
                int resultado = pilhaNumeros.pop();
                System.out.println("Saída (bin): " + Integer.toBinaryString(resultado));
                pilhaNumeros.clear(); // limpa após imprimir
                break;

            case 4: empilharOperador('+'); break;
            case 5: empilharOperador('-'); break;
            case 6: empilharOperador('*'); break;
            case 7: empilharOperador('/'); break;
            case 8: empilharOperador('^'); break;

            case 9: // número binário
                String lexema = token.getLexeme();
                if (!lexema.matches("[0-1]+"))
                    throw new SemanticError("Token não é um número binário: " + lexema, token.getPosition());
                int valor = Integer.parseInt(lexema, 2);
                pilhaNumeros.push(valor);
                System.out.println(">>> Empilhando número: " + valor + " (bin: " + lexema + ")");
                break;

            case 10: // uso de variável em expressão
                String var = token.getLexeme().toLowerCase();
                if (!variaveis.containsKey(var))
                    throw new SemanticError("Variável não declarada: " + var, token.getPosition());
                pilhaNumeros.push(variaveis.get(var));
                System.out.println(">>> Valor da variável '" + var + "': " + variaveis.get(var));
                break;

            case 11: // log (unário)
                pilhaOperador.push('L');
                break;

            case 12: // abre parêntese
                pilhaOperador.push('(');
                break;

            case 13: // final da atribuição
                while (!pilhaOperador.isEmpty()) aplicarOperador();
                if (pilhaNumeros.isEmpty())
                    throw new SemanticError("Expressão vazia na atribuição.", token.getPosition());
                int val = pilhaNumeros.pop();
                pilhaNumeros.clear();
                variaveis.put(variavelAtual, val);
                System.out.println(">>> Variável '" + variavelAtual + "' recebeu: " + val + " (bin: " + Integer.toBinaryString(val) + ")");
                break;

            case 14: // fecha parêntese
                while (!pilhaOperador.isEmpty() && pilhaOperador.peek() != '(') {
                    aplicarOperador();
                }
                if (pilhaOperador.isEmpty())
                    throw new SemanticError("Parêntese sem par correspondente", token.getPosition());
                pilhaOperador.pop(); // remove '('
                break;

            default:
                throw new SemanticError("Ação semântica desconhecida: " + action, token.getPosition());
        }
    }

    private void empilharOperador(char novoOperador) throws SemanticError {
        while (!pilhaOperador.isEmpty() &&
               (precedencia(pilhaOperador.peek()) > precedencia(novoOperador)
                || (precedencia(pilhaOperador.peek()) == precedencia(novoOperador) && novoOperador != '^'))) {
            if (pilhaOperador.peek() == '(') break; // não ultrapassa parêntese
            aplicarOperador();
        }
        pilhaOperador.push(novoOperador);
    }

    private int precedencia(char operador) {
        switch (operador) {
            case '+': case '-': return 1;
            case '*': case '/': return 2;
            case '^': return 3;
            case 'L': return 4; // log (unário) com maior precedência
            default: return 0;
        }
    }

    private void aplicarOperador() throws SemanticError {
        if (pilhaOperador.isEmpty()) return;

        char op = pilhaOperador.pop();

        if (op == '(') return; // apenas marcador de agrupamento

        if (op == 'L') {
            if (pilhaNumeros.isEmpty())
                throw new SemanticError("Log: pilha vazia");
            int val = pilhaNumeros.pop();
            if (val <= 0)
                throw new SemanticError("Log de número <= 0 não permitido");
            pilhaNumeros.push((int)(Math.log(val) / Math.log(2))); // log base 2
            return;
        }

        if (pilhaNumeros.size() < 2)
            throw new SemanticError("Operandos insuficientes para operador " + op);

        int b = pilhaNumeros.pop();
        int a = pilhaNumeros.pop();
        int resultado;

        switch (op) {
            case '+': resultado = a + b; break;
            case '-':
                resultado = a - b;
                if (resultado < 0)
                    throw new SemanticError("Subtração negativa não permitida");
                break;
            case '*': resultado = a * b; break;
            case '/':
                if (b == 0)
                    throw new SemanticError("Divisão por zero");
                resultado = a / b;
                break;
            case '^':
                if (b < 0)
                    throw new SemanticError("Expoente negativo não permitido");
                resultado = (int) Math.pow(a, b);
                break;
            default:
                throw new SemanticError("Operador desconhecido: " + op);
        }

        pilhaNumeros.push(resultado);
        System.out.println(">>> Resultado de operação '" + op + "': " + resultado);
    }
}
