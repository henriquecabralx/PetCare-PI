package petcare.ui;

/**
 * Uma das telas principais do sistema, exibida na área de conteúdo da janela.
 */
public interface Tela {

    /** Título mostrado no topo da área de conteúdo. */
    String getTitulo();

    /** Chamado sempre que a tela é exibida; deve recarregar os dados. */
    void aoExibir();

    /** Ação do atalho Ctrl+N (novo registro). */
    default void novo() { }
}
