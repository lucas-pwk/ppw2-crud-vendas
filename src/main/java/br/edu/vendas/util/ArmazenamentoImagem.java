package br.edu.vendas.util;

import br.edu.vendas.util.exception.ErroSistemaException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Gravação segura das imagens dos produtos.
 *
 * <ul>
 * <li>Aceita apenas JPG, PNG e WEBP, até {@link #TAMANHO_MAXIMO} bytes.</li>
 * <li>Confere a assinatura do arquivo (os primeiros bytes), não só a extensão:
 * um ".exe" renomeado para ".png" é recusado.</li>
 * <li>Grava com nome aleatório (UUID), ignorando o nome enviado pelo usuário,
 * o que evita sobrescrita e ataques de caminho como "../../arquivo".</li>
 * <li>A pasta fica fora do WAR, então as imagens não somem a cada novo deploy.</li>
 * </ul>
 *
 * Pasta padrão: {@code ~/vendas-uploads/produtos}. Para trocar, use
 * {@code -Dvendas.upload.dir=/caminho} ou a variável de ambiente {@code VENDAS_UPLOAD_DIR}.
 */
public final class ArmazenamentoImagem {

    /** 2 MB. O mesmo limite é usado no p:fileUpload (sizeLimit). */
    public static final long TAMANHO_MAXIMO = 2L * 1024 * 1024;

    private static final System.Logger LOG = System.getLogger(ArmazenamentoImagem.class.getName());
    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of("jpg", "jpeg", "png", "webp");
    private static final Pattern NOME_GERADO = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)$");

    private ArmazenamentoImagem() {
    }

    /** Pasta onde as imagens são gravadas. */
    public static Path diretorio() {
        String configurado = System.getProperty("vendas.upload.dir");
        if (configurado == null || configurado.isBlank()) {
            configurado = System.getenv("VENDAS_UPLOAD_DIR");
        }
        Path pasta = (configurado == null || configurado.isBlank())
                ? Paths.get(System.getProperty("user.home"), "vendas-uploads", "produtos")
                : Paths.get(configurado);
        return pasta.toAbsolutePath().normalize();
    }

    /**
     * Valida e grava a imagem.
     *
     * @return nome do arquivo gravado (é o valor salvo em Produto.caminhoImagem)
     */
    public static String salvar(String nomeOriginal, byte[] conteudo) throws ErroSistemaException {
        if (conteudo == null || conteudo.length == 0) {
            throw new ErroSistemaException("O arquivo enviado está vazio.");
        }
        if (conteudo.length > TAMANHO_MAXIMO) {
            throw new ErroSistemaException(String.format(Locale.forLanguageTag("pt-BR"),
                    "A imagem tem %.1f MB; o tamanho máximo é 2 MB.", conteudo.length / (1024.0 * 1024.0)));
        }
        String extensao = extensao(nomeOriginal);
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new ErroSistemaException("Formato não permitido. Envie uma imagem JPG, PNG ou WEBP.");
        }
        String tipoReal = detectarTipo(conteudo);
        if (tipoReal == null) {
            throw new ErroSistemaException("O conteúdo do arquivo não é uma imagem JPG, PNG ou WEBP válida.");
        }

        String nomeGerado = UUID.randomUUID() + "." + tipoReal;
        try {
            Path pasta = diretorio();
            Files.createDirectories(pasta);
            Files.write(pasta.resolve(nomeGerado), conteudo, StandardOpenOption.CREATE_NEW);
            return nomeGerado;
        } catch (IOException ex) {
            LOG.log(System.Logger.Level.ERROR, "Falha ao gravar imagem em " + diretorio(), ex);
            throw new ErroSistemaException("Não foi possível gravar a imagem no servidor.", ex);
        }
    }

    /**
     * Devolve o arquivo correspondente ao nome, ou null se o nome não tiver o formato
     * gerado por este sistema (protege contra "../" e outros caminhos).
     */
    public static Path resolver(String nome) {
        if (nome == null || !NOME_GERADO.matcher(nome).matches()) {
            return null;
        }
        Path pasta = diretorio();
        Path arquivo = pasta.resolve(nome).normalize();
        return arquivo.startsWith(pasta) ? arquivo : null;
    }

    public static void excluir(String nome) {
        Path arquivo = resolver(nome);
        if (arquivo == null) {
            return;
        }
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException ex) {
            LOG.log(System.Logger.Level.WARNING, "Não foi possível excluir a imagem " + arquivo, ex);
        }
    }

    public static String tipoConteudo(String nome) {
        if (nome.endsWith(".png")) {
            return "image/png";
        }
        if (nome.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    /** Identifica o formato pelos primeiros bytes do arquivo ("número mágico"). */
    static String detectarTipo(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "jpg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "webp";
        }
        return null;
    }

    private static String extensao(String nomeArquivo) {
        if (nomeArquivo == null) {
            return "";
        }
        int ponto = nomeArquivo.lastIndexOf('.');
        return ponto < 0 ? "" : nomeArquivo.substring(ponto + 1).toLowerCase(Locale.ROOT);
    }
}
