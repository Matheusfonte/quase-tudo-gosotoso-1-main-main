import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class Comentario implements HttpHandler {

    public static List<Comentario> comentarios = new ArrayList<>();
    private int id; // id do comentário
    private String texto; // texto que o usuário escreveu
    private Usuario autor; // quem fez o comentário
    private Receita receita; // em qual receita foi feito o comentário
    private ArrayList<Comentario> respostas; // lista de respostas a este comentário

    public Comentario() {
        this.respostas = new ArrayList<>();
    }

    public Comentario(int id, String texto, Usuario autor, Receita receita) {
        comentarios.add(this);
        this.id = id;
        this.texto = texto;
        this.autor = autor;
        this.receita = receita;
        this.respostas = new ArrayList<>();
    }

    Connection conn = DAO.createConnection();
        String sql = "INSERT INTO Cozinha (cozinha, ativo) VALUES (?,?);";

    public int getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public Usuario getAutor() {
        return autor;
    }

    public Receita getReceita() {
        return receita;
    }

    public ArrayList<Comentario> getRespostas() {
        return respostas;
    }

    public void adicionarResposta(Comentario resposta) {
        this.respostas.add(resposta);
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public void setReceita(Receita receita) {
        this.receita = receita;
    }

    public void setId(int id) {
        this.id = id;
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
        for (int i = 0; i < comentarios.size(); i++) {
            Comentario c = comentarios.get(i);
            json.append(String.format("{\"id\": \"%s\",\"texto\": \"%s\", \"autor\": \"%s\", \"receita\": \"%s\"}",
                    c.getId(), c.getTexto(), c.getAutor().getNome(), c.getReceita().getTitulo()));
            if (i < comentarios.size() - 1) json.append(",");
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

   
        String texto = body.replaceAll(".*\"texto\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sAutorId = body.replaceAll(".*\"autorId\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sReceitaId = body.replaceAll(".*\"receitaId\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        
        int id = Integer.parseInt(sId);
        int autorId = Integer.parseInt(sAutorId);
        int receitaId = Integer.parseInt(sReceitaId);


        Usuario autor = new Usuario(autorId, "Autor Simulado", "simulado@email.com");
        Receita receita = new Receita(receitaId, "Receita Simulada", "Desc Sim", null, null);
    
        new Comentario(id, texto, autor, receita);

        String response = "{\"message\": \"Comentario adicionado com sucesso\"}";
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

        String texto = body.replaceAll(".*\"texto\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        int id = Integer.parseInt(sId);

        Comentario comToUpdate = null;
        for (Comentario c : comentarios) {
            if (c.getId() == id) {
                comToUpdate = c;
                break;
            }
        }

        String response;
        int responseCode;

        if (comToUpdate != null) {
            comToUpdate.setTexto(texto);
            response = "{\"message\": \"Comentário atualizado com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Comentário não encontrado\"}";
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

        Comentario comToDelete = null;
        for (Comentario c : comentarios) {
            if (c.getId() == id) {
                comToDelete = c;
                break;
            }
        }

        String response;
        int responseCode;

        if (comToDelete != null) {
            comentarios.remove(comToDelete);
            response = "{\"message\": \"Comentário excluído com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Comentário não encontrado\"}";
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