import java.util.Scanner;
import java.util.ArrayList;

public class QuaseTudoGostoso {
    public static void main(String[] args) {
        /*
         * // criando uma categoria
         * Categoria sobremesa = new Categoria(1, "Sobremesa");
         * 
         * // criando um usuário
         * Usuario matheus = new Usuario(1, "Matheus", "matheus@email.com");
         * 
         * // criando uma receita
         * Receita bolo = new Receita(1, "Bolo de Chocolate",
         * "Receita simples e deliciosa", sobremesa, matheus);
         * 
         * // criando ingredientes
         * Ingrediente ing1 = new Ingrediente(1, "Farinha", "2 xícaras");
         * Ingrediente ing2 = new Ingrediente(2, "Ovo", "3 unidades");
         * Ingrediente ing3 = new Ingrediente(3, "Chocolate em pó", "5 colheres");
         * 
         * // criando outro usuário pra comentar
         * Usuario lais = new Usuario(2, "Lais", "lais@email.com");
         * 
         * // criando comentário
         * Comentario comentario1 = new Comentario(1, "Adorei a receita!", lais, bolo);
         * 
         * // mostrando as coisas no console
         * System.out.println("Receita: " + bolo.titulo);
         * System.out.println("Descrição: " + bolo.descricao);
         * System.out.println("Categoria: " + bolo.categoria.nome);
         * System.out.println("Cozinheiro: " + bolo.autor.nome);
         * 
         * System.out.println("\nIngredientes:");
         * System.out.println("- " + ing1.nome + " (" + ing1.quantidade + ")");
         * System.out.println("- " + ing2.nome + " (" + ing2.quantidade + ")");
         * System.out.println("- " + ing3.nome + " (" + ing3.quantidade + ")");
         * 
         * System.out.println("\nComentários:");
         * System.out.println(comentario1.autor.nome + ": " + comentario1.texto);
         */

        System.out.println("Quase Tudo Gostoso");
        System.out.println("0 - Sair");
        System.out.println("1 - Adicionar Categoria");
        System.out.println("2 - Listar Categorias");
        System.out.println("3 - Adicionar Usuario");
        System.out.println("4 - Listar Usuarios");
        System.out.println("5 - Adicionar Receita");
        System.out.println("6 - Listar Receitas");
        System.out.println("7 - Adicionar Ingrediente");
        System.out.println("8 - Listar Ingredientes");
        System.out.println("9 - Adicionar Comentario");
        System.out.println("10 - Listar Comentarios");

        int opt = -1;
        Scanner sc = new Scanner(System.in);

        ArrayList<Categoria> categorias = new ArrayList<>();
        ArrayList<Usuario> usuarios = new ArrayList<>();
        ArrayList<Receita> receitas = new ArrayList<>();
        ArrayList<Ingrediente> ingredientes = new ArrayList<>();
        ArrayList<Comentario> comentarios = new ArrayList<>();

        do {
            System.out.println("Escolha uma opção: ");
            try {
                opt = sc.nextInt();
            } catch (Exception e) {
                System.out.println("Opção inválida, tente novamente.");
                sc.next(); // limpar buffer
                opt = -1;
                continue;
            }
            sc.nextLine(); // limpar buffer

            switch (opt) {
                case 0:
                    System.out.println("Saindo...");
                    break;

                case 1:
                    System.out.println("Digite o id da categoria: ");
                    int catId = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Digite o nome da categoria: ");
                    String catNome = sc.nextLine();
                    categorias.add(new Categoria(catId, catNome));
                    System.out.println("Categoria adicionada!");
                    break;

                case 2:
                    System.out.println("Listando categorias...");
                    for (Categoria c : categorias) {
                        System.out.println(c.getId() + " - " + c.getDescricao());
                    }
                    break;

                case 3:
                    System.out.println("Digite o id do usuario: ");
                    int userId = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Digite o nome do usuario: ");
                    String userNome = sc.nextLine();
                    System.out.println("Digite o email do usuario: ");
                    String userEmail = sc.nextLine();
                    usuarios.add(new Usuario(userId, userNome, userEmail));
                    System.out.println("Usuario adicionado!");
                    break;

                case 4:
                    System.out.println("Listando usuarios...");
                    for (Usuario u : usuarios) {
                        System.out.println(u.getId() + " - " + u.getNome() + " (" + u.getEmail() + ")");
                    }
                    break;

                case 5:
                    System.out.println("Digite o id da receita: ");
                    int recId = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Digite o titulo da receita: ");
                    String recTitulo = sc.nextLine();
                    System.out.println("Digite a descricao da receita: ");
                    String recDesc = sc.nextLine();

                    System.out.println("Escolha a categoria pelo id:");
                    for (Categoria c : categorias) {
                        System.out.println(c.getId() + " - " + c.getDescricao());
                    }
                    int recCatId = sc.nextInt();
                    sc.nextLine();
                    Categoria recCat = null;
                    for (Categoria c : categorias) {
                        if (c.getId() == recCatId) {
                            recCat = c;
                            break;
                        }
                    }

                    System.out.println("Escolha o autor pelo id:");
                    for (Usuario u : usuarios) {
                        System.out.println(u.getId() + " - " + u.getNome());
                    }
                    int recUserId = sc.nextInt();
                    sc.nextLine();
                    Usuario recAutor = null;
                    for (Usuario u : usuarios) {
                        if (u.getId() == recUserId) {
                            recAutor = u;
                            break;
                        }
                    }

                    Receita novaReceita = new Receita(recId, recTitulo, recDesc, recCat, recAutor);
                    receitas.add(novaReceita);
                    if (recCat != null) {
                        recCat.adicionarReceita(novaReceita);
                    }
                    if (recAutor != null) {
                        recAutor.adicionarReceita(novaReceita);
                    }
                    System.out.println("Receita adicionada!");
                    break;

                case 6:
                    System.out.println("Listando receitas...");
                    for (Receita r : receitas) {
                        System.out.println(r.getId() + " - " + r.getTitulo() + " (Categoria: "
                                + r.getCategoria().getDescricao() + ", Autor: " + r.getAutor().getNome() + ")");
                    }
                    break;

                case 7:
                    System.out.println("Digite o id do ingrediente: ");
                    int ingId = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Digite o nome do ingrediente: ");
                    String ingNome = sc.nextLine();
                    System.out.println("Digite a quantidade do ingrediente: ");
                    String ingQtde = sc.nextLine();
                    ingredientes.add(new Ingrediente(ingId, ingNome, ingQtde));
                    System.out.println("Ingrediente adicionado!");
                    break;

                case 8:
                    System.out.println("Listando ingredientes...");
                    for (Ingrediente i : ingredientes) {
                        System.out.println(i.getId() + " - " + i.getDescricao() + " (" + i.getQuantidade() + ")");
                    }
                    break;

                case 9:
                    System.out.println("Digite o id do comentario: ");
                    int comId = sc.nextInt();
                    sc.nextLine();
                    System.out.println("Digite o texto do comentario: ");
                    String comTexto = sc.nextLine();

                    System.out.println("Escolha o autor pelo id:");
                    for (Usuario u : usuarios) {
                        System.out.println(u.getId() + " - " + u.getNome());
                    }
                    int comUserId = sc.nextInt();
                    sc.nextLine();
                    Usuario comAutor = null;
                    for (Usuario u : usuarios) {
                        if (u.getId() == comUserId) {
                            comAutor = u;
                            break;
                        }
                    }

                    System.out.println("Escolha a receita pelo id:");
                    for (Receita r : receitas) {
                        System.out.println(r.getId() + " - " + r.getTitulo());
                    }
                    int comRecId = sc.nextInt();
                    sc.nextLine();
                    Receita comReceita = null;
                    for (Receita r : receitas) {
                        if (r.getId() == comRecId) {
                            comReceita = r;
                            break;
                        }
                    }

                    Comentario novoComentario = new Comentario(comId, comTexto, comAutor, comReceita);
                    comentarios.add(novoComentario);
                    if (comReceita != null) {
                        comReceita.adicionarComentario(novoComentario);
                    }
                    System.out.println("Comentario adicionado!");
                    break;

                case 10:
                    System.out.println("Listando comentarios...");
                    for (Comentario c : comentarios) {
                        System.out.println(c.getId() + " - " + c.getTexto() + " (Autor: " + c.getAutor().getNome()
                                + ", Receita: " + c.getReceita().getDescricao() + ")");
                    }
                    break;

                default:
                    System.out.println("Opção inválida, tente novamente.");
            }

        } while (opt != 0);

        sc.close();
    }
}

//FINAL