import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class Ingrediente extends EntidadeRaiz implements HttpHandler {

    public static List<Ingrediente> ingredientes = new ArrayList<>();
    private String quantidade;
    private ArrayList<Ingrediente> ingredientesRelacionados; // Lista de ingredientes relacionados

    public Ingrediente() {
        super(0, "");
        this.ingredientesRelacionados = new ArrayList<>();
    }

    Connection conn = DAO.createConnection();
        String sql = "INSERT INTO Ingrediente (ingrediente, ativo) VALUES (?,?);";

    public Ingrediente(int id, String nome, String quantidade) {
        super(id, nome); 
        this.quantidade = quantidade;
        this.ingredientesRelacionados = new ArrayList<>();
        ingredientes.add(this);
    }

    public String getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(String quantidade) {
        this.quantidade = quantidade;
    }

    public ArrayList<Ingrediente> getIngredientesRelacionados() {
        return ingredientesRelacionados;
    }

    public void adicionarIngredienteRelacionado(Ingrediente ingrediente) {
        this.ingredientesRelacionados.add(ingrediente);
    }

    @Override
    public String toString() {
        return id + " - " + descricao + " (" + quantidade + ")";
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        if (method.equalsIgnoreCase("GET")) {
            handleGet(exchange);
        } else if (method.equalsIgnoreCase("POST")) {
            handlePost(exchange);
        } else if (method.equalsIgnoreCase("PUT")) {
            handlePut(exchange);
        } else if (method.equalsIgnoreCase("DELETE")) {
            handleDelete(exchange);
        } else {
            String response = "Método não suportado";
            byte[] bytes = response.getBytes("UTF-8");
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(405, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        }
    }

    //GET

    private void handleGet(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < ingredientes.size(); i++) {
            Ingrediente ing = ingredientes.get(i);
            json.append(String.format("{\"id\": \"%s\",\"nome\": \"%s\", \"quantidade\": \"%s\"}",
                    ing.getId(), ing.getDescricao(), ing.getQuantidade()));
            if (i < ingredientes.size() - 1) json.append(",");
        }
        json.append("]");

        byte[] bytes = json.toString().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    //POST

    private void handlePost(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        String nome = body.replaceAll(".*\"nome\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String quantidade = body.replaceAll(".*\"quantidade\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        
        int id = Integer.parseInt(sId);
        new Ingrediente(id, nome, quantidade);

        String response = "{\"message\": \"Ingrediente adicionado com sucesso\"}";
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(201, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    //PUT

    private void handlePut(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);

        String nome = body.replaceAll(".*\"nome\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String quantidade = body.replaceAll(".*\"quantidade\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        int id = Integer.parseInt(sId);

        Ingrediente ingToUpdate = null;
        for (Ingrediente i : ingredientes) {
            if (i.getId() == id) {
                ingToUpdate = i;
                break;
            }
        }

        String response;
        int responseCode;

        if (ingToUpdate != null) {
            ingToUpdate.setDescricao(nome);
            ingToUpdate.setQuantidade(quantidade);
            response = "{\"message\": \"Ingrediente atualizado com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Ingrediente não encontrado\"}";
            responseCode = 404;
        }

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(responseCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    //DELETE

    private void handleDelete(HttpExchange exchange) throws IOException {
        String query = exchange.getRequestURI().getQuery();
        String sId = query.replaceAll(".*id=([0-9]+).*", "$1");
        int id = Integer.parseInt(sId);

        Ingrediente ingToDelete = null;
        for (Ingrediente i : ingredientes) {
            if (i.getId() == id) {
                ingToDelete = i;
                break;
            }
        }

        String response;
        int responseCode;

        if (ingToDelete != null) {
            ingredientes.remove(ingToDelete);
            response = "{\"message\": \"Ingrediente excluído com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Ingrediente não encontrado\"}";
            responseCode = 404;
        }

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(responseCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}

//FINAL