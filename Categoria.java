import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class Categoria extends EntidadeRaiz implements HttpHandler {
    private ArrayList<Receita> receitas; // lista de receitas dessa categoria

    public static List<Categoria> categorias = new ArrayList<>();
    
    public Categoria(int id, String descricao) {
        super(id, descricao);

        categorias.add(this);
        this.receitas = new ArrayList<>();
    }

    public Categoria() {
        super(0, "Base");
        this.receitas = new ArrayList<>();
    }

    Connection conn = DAO.createConnection();
        String sql = "INSERT INTO Categoria (categoria, ativo) VALUES (?,?);";

    public ArrayList<Receita> getReceitas() {
        return receitas;
    }

    public void adicionarReceita(Receita receita) {
        this.receitas.add(receita);
    }

    public String toString() {
        return id + " - " + descricao;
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
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    //GET

    private void handleGet(HttpExchange exchange) throws IOException {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < categorias.size(); i++) {
            Categoria c = categorias.get(i);
            json.append(String.format("{\"id\": \"%s\",\"descricao\": \"%s\"}",
                    c.getId(), c.getDescricao()));
            if (i < categorias.size() - 1) json.append(",");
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

        String descricao = body.replaceAll(".*\"descricao\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        int id = Integer.parseInt(sId);
    
        new Categoria(id, descricao);

        String response = "{\"message\": \"Categoria adicionada com sucesso\"}";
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

        String descricao = body.replaceAll(".*\"descricao\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        int id = Integer.parseInt(sId);

        Categoria catToUpdate = null;
        for (Categoria c : categorias) {
            if (c.getId() == id) {
                catToUpdate = c;
                break;
            }
        }

        String response;
        int responseCode;

        if (catToUpdate != null) {
            catToUpdate.setDescricao(descricao);
            response = "{\"message\": \"Categoria atualizada com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Categoria não encontrada\"}";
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

        Categoria catToDelete = null;
        for (Categoria c : categorias) {
            if (c.getId() == id) {
                catToDelete = c;
                break;
            }
        }

        String response;
        int responseCode;

        if (catToDelete != null) {
            categorias.remove(catToDelete);
            response = "{\"message\": \"Categoria excluída com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Categoria não encontrada\"}";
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