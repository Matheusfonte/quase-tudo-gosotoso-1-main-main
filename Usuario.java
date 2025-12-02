import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class Usuario implements HttpHandler {

    public static List<Usuario> usuarios = new ArrayList<>();
    private int id; // id do usuário
    private String nome; // nome do usuário
    private String email; // email do usuário
    private ArrayList<Receita> receitas; // lista de receitas criadas pelo usuário

    // construtor que cria o usuário já com id, nome e email
    public Usuario() {
        this.receitas = new ArrayList<>();
    }

    public Usuario(int id, String nome, String email) {
        usuarios.add(this);
        this.id = id;
        this.nome = nome;
        this.email = email;
        this.receitas = new ArrayList<>();
    }

    Connection conn = DAO.createConnection();
        String sql = "INSERT INTO Usuario (usuario, ativo) VALUES (?,?);";

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ArrayList<Receita> getReceitas() {
        return receitas;
    }

    public void adicionarReceita(Receita receita) {
        this.receitas.add(receita);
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
        for (int i = 0; i < usuarios.size(); i++) {
            Usuario u = usuarios.get(i);
            json.append(String.format("{\"id\": \"%s\",\"nome\": \"%s\", \"email\": \"%s\"}",
                    u.getId(), u.getNome(), u.getEmail()));
            if (i < usuarios.size() - 1) json.append(",");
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
        String email = body.replaceAll(".*\"email\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        
        int id = Integer.parseInt(sId);
    
        new Usuario(id, nome, email);

        String response = "{\"message\": \"Usuario adicionado com sucesso\"}";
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
        String email = body.replaceAll(".*\"email\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        int id = Integer.parseInt(sId);

        Usuario userToUpdate = null;
        for (Usuario u : usuarios) {
            if (u.getId() == id) {
                userToUpdate = u;
                break;
            }
        }

        String response;
        int responseCode;

        if (userToUpdate != null) {
            userToUpdate.setNome(nome);
            userToUpdate.setEmail(email);
            response = "{\"message\": \"Usuário atualizado com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Usuário não encontrado\"}";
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

        Usuario userToDelete = null;
        for (Usuario u : usuarios) {
            if (u.getId() == id) {
                userToDelete = u;
                break;
            }
        }

        String response;
        int responseCode;

        if (userToDelete != null) {
            usuarios.remove(userToDelete);
            response = "{\"message\": \"Usuário excluído com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Usuário não encontrado\"}";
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