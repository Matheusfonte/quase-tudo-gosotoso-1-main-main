import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class Receita implements HttpHandler {

    public static List<Receita> receitas = new ArrayList<>();
    private int id; // id da receita
    private String titulo; // nome da receita
    private String descricao; // descrição da receita
    private Categoria categoria; // a categoria que essa receita pertence
    private Usuario autor; // o autor da receita
    private ArrayList<Ingrediente> ingredientes;
    private ArrayList<Comentario> comentarios;

    public Receita() {
        this.ingredientes = new ArrayList<>();
        this.comentarios = new ArrayList<>();
    }

    public Receita(int id, String titulo, String descricao, Categoria categoria, Usuario autor) {
        receitas.add(this);
        this.id = id;
        this.titulo = titulo;
        this.descricao = descricao;
        this.categoria = categoria;
        this.autor = autor;
        this.ingredientes = new ArrayList<>();
        this.comentarios = new ArrayList<>();
    }

    Connection conn = DAO.createConnection();
        String sql = "INSERT INTO Receita (receita, ativo) VALUES (?,?);";

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public Usuario getAutor() {
        return autor;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public void setAutor(Usuario autor) {
        this.autor = autor;
    }

    public void setId(int id) {
        this.id = id;
    }

    public ArrayList<Ingrediente> getIngredientes() {
        return ingredientes;
    }

    public ArrayList<Comentario> getComentarios() {
        return comentarios;
    }

    public void adicionarIngrediente(Ingrediente ingrediente) {
        this.ingredientes.add(ingrediente);
    }

    public void adicionarComentario(Comentario comentario) {
        this.comentarios.add(comentario);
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
        for (int i = 0; i < receitas.size(); i++) {
            Receita r = receitas.get(i);
            json.append(String.format("{\"id\": \"%s\",\"titulo\": \"%s\", \"descricao\": \"%s\", \"categoria\": \"%s\", \"autor\": \"%s\"}",
                    r.getId(), r.getTitulo(), r.getDescricao(), r.getCategoria().getDescricao(), r.getAutor().getNome()));
            if (i < receitas.size() - 1) json.append(",");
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

        
        String titulo = body.replaceAll(".*\"titulo\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String descricao = body.replaceAll(".*\"descricao\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sCategoriaId = body.replaceAll(".*\"categoriaId\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sAutorId = body.replaceAll(".*\"autorId\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        
        int id = Integer.parseInt(sId);
        int categoriaId = Integer.parseInt(sCategoriaId);
        int autorId = Integer.parseInt(sAutorId);


        Categoria categoria = new Categoria(categoriaId, "Categoria Simulada");
        Usuario autor = new Usuario(autorId, "Autor Simulado", "simulado@email.com");
    
        new Receita(id, titulo, descricao, categoria, autor);

        String response = "{\"message\": \"Receita adicionada com sucesso\"}";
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

        String titulo = body.replaceAll(".*\"titulo\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String descricao = body.replaceAll(".*\"descricao\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        String sId = body.replaceAll(".*\"id\"\\s*:\\s*\"([^\"]+)\".*", "$1");
        int id = Integer.parseInt(sId);

        Receita recToUpdate = null;
        for (Receita r : receitas) {
            if (r.getId() == id) {
                recToUpdate = r;
                break;
            }
        }

        String response;
        int responseCode;

        if (recToUpdate != null) {
            recToUpdate.setTitulo(titulo);
            recToUpdate.setDescricao(descricao);
            response = "{\"message\": \"Receita atualizada com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Receita não encontrada\"}";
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

        Receita recToDelete = null;
        for (Receita r : receitas) {
            if (r.getId() == id) {
                recToDelete = r;
                break;
            }
        }

        String response;
        int responseCode;

        if (recToDelete != null) {
            receitas.remove(recToDelete);
            response = "{\"message\": \"Receita excluída com sucesso\"}";
            responseCode = 200;
        } else {
            response = "{\"message\": \"Receita não encontrada\"}";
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