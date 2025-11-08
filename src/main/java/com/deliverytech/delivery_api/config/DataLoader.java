package com.deliverytech.delivery_api.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.deliverytech.delivery_api.model.Cliente;
import com.deliverytech.delivery_api.model.Produto;
import com.deliverytech.delivery_api.model.Restaurante;
import com.deliverytech.delivery_api.repository.ClienteRepository;
import com.deliverytech.delivery_api.repository.ProdutoRepository;
import com.deliverytech.delivery_api.repository.RestauranteRepository;


@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private RestauranteRepository restauranteRepository;

    @Autowired
    private ProdutoRepository produtoRepository;

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== INICIANDO CARGA DE DADOS DE TESTE ===");

        // Inserir dados de teste (sem limpar dados existentes)
        inserirClientes();
        inserirRestaurantes();

        System.out.println("=== CARGA DE DADOS CONCLUÍDA ===");
        
        // ✅ ADICIONAR: Spring Boot iniciada com sucesso + Bender
        System.out.println("\n✅ Spring Boot Application iniciada com sucesso!");
        
        
        // ✅ INFORMAR sobre captura automática
        System.out.println("\n SISTEMA DE CAPTURA AUTOMÁTICA ATIVO!");
        System.out.println("📁 Respostas serão salvas em: ./entregaveis/");
        System.out.println("🔄 Faça requisições para /api/* e veja os arquivos sendo gerados!\n");
    }


private void inserirClientes() {
    System.out.println("--- Inserindo clientes ---");
    Cliente cliente1 = new Cliente(null, "Assurbanipal Esbregonévio", "assurbanipal@email.com",
            "11988122233", "Rua Olavo Egídio, 99 - Santana, São Paulo - SP", LocalDateTime.now(), true, null);
    Cliente cliente2 = new Cliente(null, "Zoraide Ximena Yaconis", "zoraide.xy@email.com",
            "21998765432", "Av. Atlântica, 1500 - Copacabana, Rio de Janeiro - RJ", LocalDateTime.now(), true, null);
    Cliente cliente3 = new Cliente(null, "Ubirajara Quaresma Valença", "ubirajaramqv@email.com",
            "31977665544", "Rua da Bahia, 456 - Centro, Belo Horizonte - MG", LocalDateTime.now(), false, null);
    Cliente cliente4 = new Cliente(null, "Hermengarda Teodósia Siqueira", "hermengarda.ts@email.com",
            "41999887766", "Rua XV de Novembro, 789 - Centro, Curitiba - PR", LocalDateTime.now(), true, null);
    Cliente cliente5 = new Cliente(null, "Odorico Paraguaçu Quintanilha", "odorico.pq@email.com",
            "71988776655", "Ladeira da Barra, 321 - Barra, Salvador - BA", LocalDateTime.now(), true, null);
    Cliente cliente6 = new Cliente(null, "Nabucodonosor Malaquias Jasmim", "nabuco.mj@email.com",
            "81981234567", "Rua da Aurora, 100 - Boa Vista, Recife - PE", LocalDateTime.now(), true, null);
    Cliente cliente7 = new Cliente(null, "Isolda Kátia Lins", "isolda.kl@email.com",
            "91987651234", "Av. Nazaré, 500 - Nazaré, Belém - PA", LocalDateTime.now(), true, null);
    Cliente cliente8 = new Cliente(null, "Deocleciano Valdemar Zapolski", "deocleciano.vz@email.com",
            "62996543210", "Av. Goiás, 800 - Centro, Goiânia - GO", LocalDateTime.now(), false, null);
    Cliente cliente9 = new Cliente(null, "Ludovina Gertrudes Fagundes", "ludovina.gf@email.com",
            "51991122334", "Av. Ipiranga, 2500 - Praia de Belas, Porto Alegre - RS", LocalDateTime.now(), false, null);
    Cliente cliente10 = new Cliente(null, "Berenice Carlota Albuquerque", "berenice.ca@email.com",
            "98981112222", "Rua Portugal, 200 - Centro, São Luís - MA", LocalDateTime.now(), true, null);
    List<Cliente> clientes = new ArrayList<>(Arrays.asList(
            cliente1, cliente2, cliente3, cliente4, cliente5,
            cliente6, cliente7, cliente8, cliente9, cliente10
    ));
    clienteRepository.saveAll(clientes);
    System.out.println("✓ 10 clientes inseridos");
}

private void inserirRestaurantes() {
    System.out.println("--- Inserindo restaurantes ---");

    Restaurante restaurante1 = new Restaurante();
    restaurante1.setNome("Pizza Express");
    restaurante1.setTelefone("1133333333");
    restaurante1.setTaxaEntrega(new BigDecimal("3.50"));
    restaurante1.setAtivo(true);

    Restaurante restaurante2 = new Restaurante();
    restaurante2.setNome("Burger King");
    restaurante2.setTelefone("1144444444");
    restaurante2.setTaxaEntrega(new BigDecimal("4.00"));
    restaurante2.setAtivo(true);

    Restaurante restaurante3 = new Restaurante();
    restaurante3.setNome("Sushi House");
    restaurante3.setTelefone("1155555555");
    restaurante3.setTaxaEntrega(new BigDecimal("5.50"));
    restaurante3.setAtivo(true);

    Restaurante restaurante4 = new Restaurante();
    restaurante4.setNome("Gyros Athenas");
    restaurante4.setTelefone("1166666666");
    restaurante4.setTaxaEntrega(new BigDecimal("6.50"));
    restaurante4.setAtivo(true);

    Restaurante restaurante5 = new Restaurante();
    restaurante5.setNome("Chiparia do Porto");
    restaurante5.setTelefone("1177777777");
    restaurante5.setTaxaEntrega(new BigDecimal("2.50"));
    restaurante5.setAtivo(true);
    List<Restaurante> restaurantesToSave = Arrays.asList(restaurante1, restaurante2, restaurante3, restaurante4, restaurante5);
    restauranteRepository.saveAll(Objects.requireNonNull(restaurantesToSave));
    System.out.println("✓ 5 restaurantes inseridos");
    System.out.println("✓ 5 restaurantes inseridos");

    // Inserir produtos após restaurantes para poder associá-los
    inserirProdutos();
}

private void inserirProdutos() {
    System.out.println("--- Inserindo Produtos ---");
    // Buscar restaurantes para associar aos produtos
    List<Restaurante> restaurantes = restauranteRepository.findAll();
    Restaurante pizzaExpress = restaurantes.stream().filter(r -> r.getNome().equals("Pizza Express")).findFirst().orElse(null);
    Restaurante burgerKing = restaurantes.stream().filter(r -> r.getNome().equals("Burger King")).findFirst().orElse(null);
    Restaurante sushiHouse = restaurantes.stream().filter(r -> r.getNome().equals("Sushi House")).findFirst().orElse(null);
    Restaurante gyrosAthenas = restaurantes.stream().filter(r -> r.getNome().equals("Gyros Athenas")).findFirst().orElse(null);
    Restaurante chipariaPorto = restaurantes.stream().filter(r -> r.getNome().equals("Chiparia do Porto")).findFirst().orElse(null);

    Produto produto1 = new Produto();
    produto1.setNome("Pizza Margherita");
    produto1.setCategoria("Pizza");
    produto1.setDescricao("Pizza clássica com molho de tomate, mussarela e manjericão");
    produto1.setPreco(new BigDecimal("25.90"));
    produto1.setRestaurante(pizzaExpress);
    produto1.setAtivo(true);

    Produto produto2 = new Produto();
    produto2.setNome("Pizza Pepperoni");
    produto2.setCategoria("Pizza");
    produto2.setDescricao("Pizza com molho de tomate, mussarela e pepperoni");
    produto2.setPreco(new BigDecimal("29.90"));
    produto2.setRestaurante(pizzaExpress);
    produto2.setAtivo(true);

    Produto produto3 = new Produto();
    produto3.setNome("Big Burger");
    produto3.setCategoria("Hambúrguer");
    produto3.setDescricao("Hambúrguer duplo com queijo, alface, tomate e molho especial");
    produto3.setPreco(new BigDecimal("18.50"));
    produto3.setRestaurante(burgerKing);
    produto3.setAtivo(true);

    Produto produto4 = new Produto();
    produto4.setNome("Batata Frita Grande");
    produto4.setCategoria("Acompanhamento");
    produto4.setDescricao("Porção grande de batatas fritas crocantes");
    produto4.setPreco(new BigDecimal("8.90"));
    produto4.setRestaurante(burgerKing);
    produto4.setAtivo(true);

    Produto produto5 = new Produto();
    produto5.setNome("Sushi de Salmão");
    produto5.setCategoria("Sushi");
    produto5.setDescricao("8 peças de sushi de salmão fresco");
    produto5.setPreco(new BigDecimal("32.00"));
    produto5.setRestaurante(sushiHouse);
    produto5.setAtivo(true);

    Produto produto6 = new Produto();
    produto6.setNome("Hot Roll");
    produto6.setCategoria("Sushi");
    produto6.setDescricao("8 peças de hot roll empanado com salmão");
    produto6.setPreco(new BigDecimal("28.50"));
    produto6.setRestaurante(sushiHouse);
    produto6.setAtivo(true);

    Produto produto7 = new Produto();
    produto7.setNome("Gyros de Cordeiro");
    produto7.setCategoria("Espeto");
    produto7.setDescricao("Espeto de cordeiro grelhado com molho tzatziki, tomate e cebola roxa");
    produto7.setPreco(new BigDecimal("35.90"));
    produto7.setRestaurante(gyrosAthenas);
    produto7.setAtivo(true);

    Produto produto8 = new Produto();
    produto8.setNome("Souvlaki de Frango");
    produto8.setCategoria("Espeto");
    produto8.setDescricao("Espetinho de frango marinado com ervas gregas e batata frita");
    produto8.setPreco(new BigDecimal("28.50"));
    produto8.setRestaurante(gyrosAthenas);
    produto8.setAtivo(true);

    Produto produto9 = new Produto();
    produto9.setNome("Fish & Chips Tradicional");
    produto9.setCategoria("Peixe");
    produto9.setDescricao("Filé de bacalhau empanado com batatas fritas e molho tártaro");
    produto9.setPreco(new BigDecimal("42.90"));
    produto9.setRestaurante(chipariaPorto);
    produto9.setAtivo(true);

    Produto produto10 = new Produto();
    produto10.setNome("Porção de Camarão Empanado");
    produto10.setCategoria("Frutos do Mar");
    produto10.setDescricao("500g de camarão empanado com molho agridoce");
    produto10.setPreco(new BigDecimal("52.00"));
    produto10.setRestaurante(chipariaPorto);
    produto10.setAtivo(true);

    List<Produto> produtosToSave = Arrays.asList(
        produto1, produto2, produto3, produto4, produto5, 
        produto6, produto7, produto8, produto9, produto10
    );
    produtoRepository.saveAll(Objects.requireNonNull(produtosToSave));
    System.out.println("✓ 10 produtos inseridos");
}
}