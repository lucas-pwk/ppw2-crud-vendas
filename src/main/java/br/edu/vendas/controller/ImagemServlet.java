package br.edu.vendas.controller;

import br.edu.vendas.util.ArmazenamentoImagem;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Entrega as imagens dos produtos gravadas fora do WAR.
 * Ex.: /imagens/3f2a...c1.png  →  ~/vendas-uploads/produtos/3f2a...c1.png
 *
 * Só serve nomes no formato gerado pelo sistema (UUID + extensão), então não
 * é possível usar este endereço para ler outros arquivos do servidor.
 */
@WebServlet(name = "ImagemServlet", urlPatterns = {"/imagens/*"})
public class ImagemServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String caminho = request.getPathInfo();
        String nome = (caminho == null || caminho.length() < 2) ? null : caminho.substring(1);

        Path arquivo = ArmazenamentoImagem.resolver(nome);
        if (arquivo == null || !Files.isRegularFile(arquivo)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(ArmazenamentoImagem.tipoConteudo(nome));
        response.setContentLengthLong(Files.size(arquivo));
        // O nome é único (UUID): uma imagem trocada sempre ganha um endereço novo
        response.setHeader("Cache-Control", "public, max-age=604800, immutable");
        response.setHeader("X-Content-Type-Options", "nosniff");
        Files.copy(arquivo, response.getOutputStream());
    }
}
