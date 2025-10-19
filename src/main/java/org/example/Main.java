import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.util.NoSuchElementException;

public class AcompanharPreco {

    public static void main(String[] args) {
        // URL do produto no Mercado Livre
        String url = "https://www.mercadolivre.com.br/estocasa-cadeira-ergonometra-escritorio-estofado-confortavel-premium-cor-preto-material-do-estofamento-tecido/p/MLB28467432#polycard_client=search-nordic&searchVariation=MLB28467432&wid=MLB3678290879&position=4&search_layout=grid&type=product&tracking_id=26065c4c-e7d0-4f4b-b642-95ee98a294fa&sid=search";

        // Seletor CSS para o preço (a fração do valor)
        String seletorPreco = ".andes-money-amount__fraction";

        // É importante simular um navegador para evitar bloqueios
        String userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36";

        try {
            // 1. Conecta à URL com um User-Agent e obtém o documento HTML
            System.out.println("Buscando HTML de: " + url);
            Document doc = Jsoup.connect(url)
                    .userAgent(userAgent) // Define o User-Agent
                    .timeout(10000)       // Define um timeout de 10 segundos
                    .get();
            System.out.println("HTML recebido com sucesso.");

            // 2. Seleciona todos os elementos que correspondem ao seletor de preço
            Elements precos = doc.select(seletorPreco);

            // 3. Pega o ÚLTIMO elemento encontrado (equivalente ao .last() do Cheerio)
            Element elementoPreco = precos.last(); // Pode retornar null se precos estiver vazio

            if (elementoPreco != null) {
                // 4. Extrai o texto do elemento e remove espaços em branco extras
                String precoTextoBruto = elementoPreco.text().trim();
                System.out.println("Texto capturado bruto: " + precoTextoBruto);

                // 5. Remove todos os caracteres que NÃO são dígitos (equivalente a /[^\d]/g)
                String precoTextoLimpo = precoTextoBruto.replaceAll("[^\\d]", "");

                if (!precoTextoLimpo.isEmpty()) {
                    // 6. Converte o texto limpo para um número inteiro
                    int preco = Integer.parseInt(precoTextoLimpo);
                    System.out.printf("💺 Preço atual da cadeira: R$ %d%n", preco);
                } else {
                    System.err.println("Não foi possível extrair um valor numérico do preço.");
                }
            } else {
                System.err.println("Seletor de preço '" + seletorPreco + "' não encontrado ou retornou vazio.");
            }

        } catch (IOException e) {
            System.err.println("Erro ao tentar buscar a URL '" + url + "': " + e.getMessage());
            // e.printStackTrace(); // Descomente para ver mais detalhes do erro de rede/conexão
        } catch (IllegalArgumentException e) {
            System.err.println("URL inválida: '" + url + "'. " + e.getMessage());
        } catch (NumberFormatException e) {
            System.err.println("Erro ao converter o preço para número: " + e.getMessage());
        } catch (NoSuchElementException e) {
            System.err.println("A lista de elementos de preço estava vazia. Seletor '" + seletorPreco + "' não encontrou nada.");
        } catch (Exception e) { // Captura genérica para outros erros inesperados
            System.err.println("Ocorreu um erro inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }
}