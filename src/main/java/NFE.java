/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

import java.math.BigDecimal;

import controller.Controller;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.util.PDFTextStripper;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import util.*;
import util.Dialog;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.time.Duration;
import java.util.List;
import java.util.*;

import static util.DataUtil.dateTimeToString;
import static util.Dialog.fecharDialog;
import static util.DriverUtils.*;
import static util.PageUtils.*;

/**
 * @author Gabriel Alves da Silva Diógenes
 */

public class NFE {

    private static final Date dataMaquina = new Date();
    private static Date dataInicio = null;
    private static Date dataFim = null;
    private static WebDriver driver;
    public static boolean deuErro = false;
    private static Controller controller = null;
    private static Map<String, List<String>> listaConsultaNFeDemonst = new HashMap<>();
    private static Map<String, List<String>> listaDadosNFeAtualizada = new HashMap<>();
    private static Dialog dialog;
    private static ConexaoBD estabelecerConexao;
    private static final String CAMINHO_ROBO = "C:\\ROBOS\\ELABORA_NFE";
    private static final String CAMINHO_RELATORIO = CAMINHO_ROBO + "\\RELATORIO";
    private static String caminho_site = "https://www.nfse.gov.br/EmissorNacional/Login?ReturnUrl=%2fEmissorNacional%2f";
    private static final Map<String, List<String>> dadosAtualizados = new HashMap<>();


    public static boolean inicializarConexao() {
        estabelecerConexao = new ConexaoBD();
        boolean conectado = estabelecerConexao.connect();
        System.out.println("Banco conectado: " + conectado);

        if (!conectado) {
            System.out.println("CONEXÃO COM BANCO DE DADOS NÃO FOI ESTABELECIDA! REINICIE O SISTEMA!");
            return false;
        }
        controller = new Controller(estabelecerConexao.getConexao());
        return true;
    }

    private static void desconectarBD() {
        System.out.println("Banco desconectado: " + estabelecerConexao.disconnect());
    }

    public static void buscarDados() {
        try {
            mostrarProcesso(null, null, true, "Buscando Dados no Banco de Dados...", null);
            listaConsultaNFeDemonst = controller.buscarDados();
            String processoAtual = listaConsultaNFeDemonst.isEmpty() ? "<span style='color:#f5ae10'>SEM DADOS PARA REALIZAR A CONSULTA !</span>" : "<span style='color:green'>DADOS BUSCADOS COM SUCESSO !</span>";
            mostrarProcesso(null, null, false, processoAtual, null);

        } catch (Exception e) {
            e.printStackTrace();
            try {
                Thread.sleep(1000);
            } catch (InterruptedException ex) {
                e.printStackTrace();
            }
        }
    }

    private static void mostrarProcesso(String nrProcesso, String nrBl, boolean novo, String processoAtual, Boolean atualizado) {

        String textDialog = "";

        if (novo) {
            String titulo = "ElaboraNFE";
            textDialog = "<html><body> PROCESSOS... <br><br> \t " + processoAtual + " <br><br> ";
            dialog = new Dialog(titulo, textDialog, 400, 900);

        } else if (nrProcesso != null) {

            if (atualizado != null) {
                textDialog = "\t Nota Atualizada: " + nrProcesso + " - " + nrBl + " = " + ((atualizado) ? "<span style='color:green'>OK" : "<span style='color:red'>FALHOU") + "</span><br/>";
                dialog.adicionarText(textDialog);
            }

        } else {
            textDialog = "\t " + processoAtual + " <br><br> ";
            dialog.adicionarText(textDialog);
        }

        System.out.println(textDialog.replace("<html><body>", "").replace("<br><br>", ""));
    }

    private static void abrirNavegadorWeb() {
        System.setProperty("webdriver.chrome.driver", "C:/ROBOS/chromedriver_win32/chromedriver.exe");
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", CAMINHO_ROBO);
        prefs.put("download.prompt_for_download", false);
        prefs.put("download.directory_upgrade", true);
        prefs.put("safebrowsing.enabled", true);
        options.setExperimentalOption("prefs", prefs);
        String userProfile = System.getProperty("user.home") + "\\AppData\\Local\\Google\\Chrome\\User Data\\elaboraNFE";
        options.addArguments("user-data-dir=" + userProfile);
        options.addArguments("--start-maximized");
        driver = new ChromeDriver(options);
    }

    private static boolean login() throws InterruptedException, AWTException, FileNotFoundException {
        driver.navigate().to(caminho_site);
        if (foiEncontradoElementos(driver, By.cssSelector("body > section > div > div > div:nth-child(2) > div:nth-child(2) > div:nth-child(2) > div > a"))) {
            Thread.sleep(2000);
            Thread clickThread = new Thread(() -> {
                try {
                    driver.findElement(By.cssSelector(
                            "body > section > div > div > div:nth-child(2) > div:nth-child(2) > div:nth-child(2) > div > a"
                    )).click();
                    System.out.println("Clique executado com sucesso!");
                } catch (Exception e) {
                    System.out.println("Falha ao clicar: " + e.getMessage());
                }
            });

            clickThread.start();
            Thread.sleep(7000);
            Robot acessaSite = new Robot();
            Scanner arqPrincipal = new Scanner(new FileReader(CAMINHO_ROBO + "\\certificado.ini")).useDelimiter("#|\n|\r\n");

            while (arqPrincipal.hasNextLine()) {
                int numeroCert = Integer.parseInt(arqPrincipal.next());
                if (numeroCert > 1) {
                    for (int i = 2; i <= numeroCert; i++) {
                        acessaSite.keyPress(KeyEvent.VK_DOWN);
                        acessaSite.delay(500);
                        acessaSite.keyRelease(KeyEvent.VK_DOWN);
                        Thread.sleep(1000);
                    }
                }
            }
            acessaSite.keyPress(KeyEvent.VK_ENTER);
            acessaSite.delay(500);
            acessaSite.keyRelease(KeyEvent.VK_ENTER);
            if (foiEncontradoElementos(driver, By.cssSelector("body > nav.navbar.navbar-default.navbar-static-top > div"), 15)) {
                System.out.println("Login realizado com sucesso");
                return true;
            }
        }
        return false;
    }

    private static boolean preecherDadosPessoas(String dataServiço, String cnpj) throws InterruptedException {

        if (foiEncontradoElementos(driver, By.cssSelector("#DataCompetencia"))) {
            driver.findElement(By.cssSelector("#DataCompetencia")).sendKeys(dataServiço);
            Thread.sleep(500);
            driver.findElement(By.cssSelector("body > div.container.container-body > form > div.pnlCollapse.semi-aberto.emitente > h2")).click();

            if (verificarErro()) {
                System.out.println("Data de serviço não encontrada");
                return false;
            }

            WebElement elemento = driver.findElement(By.cssSelector("#SimplesNacional_RegimeApuracaoTributosSN_chosen > a"));
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", elemento);
            Thread.sleep(500);
            elemento.click();
            Thread.sleep(500);
            WebElement ulElement = driver.findElement(By.cssSelector("#SimplesNacional_RegimeApuracaoTributosSN_chosen .chosen-results"));
            List<WebElement> opcoes = ulElement.findElements(By.tagName("li"));
            Thread.sleep(1500);

            for (WebElement opcao : opcoes) {
                String texto = opcao.getText().trim();
                if (texto.equals("Regime de apuração dos tributos federais e municipal pelo Simples Nacional")) {
                    opcao.click();
                    break;
                }
            }

            driver.findElement(By.cssSelector("#pnlTomador > div:nth-child(2) > div > div > div:nth-child(2) > label > span > i")).click();
            Thread.sleep(500);
            driver.findElement(By.cssSelector("#Tomador_Inscricao")).sendKeys(cnpj);
            Thread.sleep(500);
            driver.findElement(By.cssSelector("#btn_Tomador_Inscricao_pesquisar")).click();

            if(cnpj.equals("03126940000110")){
                System.out.println("Trocando cep errado");
                if(foiEncontradoElementos(driver,By.cssSelector("#Tomador_EnderecoNacional_CEP"))){
                    driver.findElement(By.cssSelector("#Tomador_EnderecoNacional_CEP")).click();
                    Thread.sleep(500);
                    driver.findElement(By.cssSelector("#Tomador_EnderecoNacional_CEP")).clear();
                    driver.findElement(By.cssSelector("#Tomador_EnderecoNacional_CEP")).sendKeys("39243970");
                    Thread.sleep(500);
                    driver.findElement(By.cssSelector("#btn_Tomador_EnderecoNacional_CEP")).click();
                    Thread.sleep(1000);
                }else{
                    System.out.println("Não conseguiu trocar cep");
                    return false;
                }
            }

            if (verificarErro()) {
                System.out.println("CNPJ não encontrado");
                return false;
            }

        } else return false;

        apertaBotaoAvancar();
        if (verificarErro()) return false;
        return true;
    }

    private static boolean preencherDadosServico(String descricao) throws InterruptedException {

        if (foiEncontradoElementos(driver, By.cssSelector("#pnlLocalPrestacao > div > div > div.col-md-7 > div > span.select2.select2-container.select2-container--default > span.selection > span"))) {
            driver.findElement(By.cssSelector("#pnlLocalPrestacao > div > div > div.col-md-7 > div > span.select2.select2-container.select2-container--default > span.selection > span")).click();
            Thread.sleep(500);
            driver.findElement(By.cssSelector("body > span > span > span.select2-search.select2-search--dropdown > input")).sendKeys("Belo Horizonte");
            if (foiEncontradoElementos(driver, By.cssSelector("#select2-LocalPrestacao_CodigoMunicipioPrestacao-results > li"), 10)) {
                WebElement elemento = driver.findElement(By.cssSelector("#select2-LocalPrestacao_CodigoMunicipioPrestacao-results > li"));
                String cidade = elemento.getText();
                if (cidade.equals("Belo Horizonte/MG")) {
                    elemento.click();
                } else return false;
            }

            driver.findElement(By.cssSelector("#pnlServicoPrestado > div > div:nth-child(1) > div > div > span.select2.select2-container.select2-container--default > span.selection > span")).click();
            driver.findElement(By.cssSelector("body > span > span > span.select2-search.select2-search--dropdown > input")).sendKeys("33.01.01");
            if (foiEncontradoElementos(driver, By.cssSelector("#select2-ServicoPrestado_CodigoTributacaoNacional-results > li"), 10)) {
                WebElement elemento2 = driver.findElement(By.cssSelector("#select2-ServicoPrestado_CodigoTributacaoNacional-results > li"));
                String cidade = elemento2.getText();
                if (cidade.contains("33.01.01")) {
                    elemento2.click();
                } else return false;
            }
            Thread.sleep(1000);
            driver.findElement(By.cssSelector("#ServicoPrestado_CodigoComplementarMunicipal_chosen > a")).click();
            Thread.sleep(1000);
            driver.findElement(By.cssSelector("#ServicoPrestado_CodigoComplementarMunicipal_chosen > div > ul > li")).click();
            driver.findElement(By.cssSelector("#pnlServicoPrestado > div > div.form-group.form-group-lg > div > div:nth-child(1) > label > span")).click();
            Thread.sleep(1000);
            driver.findElement(By.cssSelector("#ServicoPrestado_Descricao")).sendKeys(descricao);
            Thread.sleep(1000);

            driver.findElement(By.cssSelector("#ServicoPrestado_CodigoNBS_chosen > a")).click();
            driver.findElement(By.cssSelector("#ServicoPrestado_CodigoNBS_chosen > div > div > input[type=text]")).sendKeys("102040000");
            Thread.sleep(1500);
            if (foiEncontradoElementos(driver, By.cssSelector("#ServicoPrestado_CodigoNBS_chosen > div > ul > li"), 10)) {
                WebElement elemento = driver.findElement(By.cssSelector("#ServicoPrestado_CodigoNBS_chosen > div > ul > li"));
                String cidade = elemento.getText();
                if (cidade.contains("102040000")) {
                    elemento.click();
                } else return false;
            }

        } else return false;

        apertaBotaoAvancar();
        if (verificarErro()) return false;
        return true;
    }

    public static boolean elementoEClicavel(By locator) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
            wait.until(ExpectedConditions.elementToBeClickable(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private static boolean preecherDadosValores(String valor, String aliquota, String aliquotaSimplesNacional) throws InterruptedException {

        if (aliquota != null) {
            BigDecimal valor2 = new BigDecimal(aliquota.replace(",", "."));

            NumberFormat nf = NumberFormat.getNumberInstance(new Locale("pt", "BR"));
            nf.setMinimumFractionDigits(2);
            nf.setMaximumFractionDigits(2);
            aliquota = nf.format(valor2);
        }
        double valorDouble = Double.parseDouble(valor);
        DecimalFormat df = new DecimalFormat("#,##0.00");
        DecimalFormatSymbols dfs = new DecimalFormatSymbols();
        dfs.setDecimalSeparator(',');
        dfs.setGroupingSeparator('.');
        df.setDecimalFormatSymbols(dfs);
        String valorFormatado = df.format(valorDouble);

        if (foiEncontradoElementos(driver, By.cssSelector("#Valores_ValorServico"), 10)) {
            driver.findElement(By.cssSelector("#Valores_ValorServico")).click();
            driver.findElement(By.cssSelector("#Valores_ValorServico")).sendKeys(valorFormatado);
            Thread.sleep(1000);

            if (aliquota != null) {
                System.out.println("Clicando em sim...");
                driver.findElement(By.cssSelector("#pnlOperacaoTributavel > div:nth-child(5) > div.radio-options > div:nth-child(2) > div > label > span > i")).click();
                Thread.sleep(1000);
                driver.findElement(By.cssSelector("#pnlRetencao > div.form-group.form-group-lg > div > div:nth-child(1) > div > label > span > i")).click();
                Thread.sleep(500);
                driver.findElement(By.cssSelector("#ISSQN_AliquotaInformada")).sendKeys(aliquota);
            } else {
                System.out.println("Clicando em não...");
                driver.findElement(By.cssSelector("#pnlOperacaoTributavel > div:nth-child(5) > div.radio-options > div.inline-block > div > label > span")).click();
            }
            driver.findElement(By.cssSelector("#TributacaoFederal_PISCofins_SituacaoTributaria_chosen > a > span")).click();
            Thread.sleep(500);
            driver.findElement(By.cssSelector("#TributacaoFederal_PISCofins_SituacaoTributaria_chosen > a > span")).click();
            Thread.sleep(500);
            driver.findElement(By.cssSelector("#TributacaoFederal_PISCofins_SituacaoTributaria_chosen > div > div > input[type=text]")).sendKeys("Operação sem Incidência da Contribuição");
            Thread.sleep(1500);

            System.out.println("Escolhendo Situação Tributária do PIS/COFINS");
            WebElement ulElement = driver.findElement(By.cssSelector("#TributacaoFederal_PISCofins_SituacaoTributaria_chosen > div > ul"));
            Thread.sleep(1500);
            List<WebElement> opcoes = ulElement.findElements(By.tagName("li"));
            opcoes.get(0).click();
            Thread.sleep(1000);
            System.out.println("Escolhendo Tipo de retenção do PIS/COFINS/CSLL");
            if (elementoEClicavel(By.cssSelector("#TributacaoFederal_PISCofins_TipoRetencao_chosen"))) {
                driver.findElement(By.cssSelector("#TributacaoFederal_PISCofins_TipoRetencao_chosen")).click();
                Thread.sleep(1000);
                WebElement ulElement2 = driver.findElement(By.cssSelector("#TributacaoFederal_PISCofins_TipoRetencao_chosen > div > ul"));
                List<WebElement> opcoes2 = ulElement2.findElements(By.tagName("li"));
                for (WebElement opcao : opcoes2) {
                    String texto = opcao.getText().trim();
                    if (texto.equals("PIS/COFINS/CSLL Não Retidos")) {
                        opcao.click();
                        break;
                    }
                }
            }
            driver.findElement(By.cssSelector("#ValorTributos_AliquotaSN")).clear();
            driver.findElement(By.cssSelector("#ValorTributos_AliquotaSN")).sendKeys(aliquotaSimplesNacional);
            Thread.sleep(1000);

        } else return false;

        apertaBotaoAvancar();
        if (verificarErro()) return false;
        return true;
    }

    private static void apertaBotaoAvancar() {
        if (foiEncontradoElementos(driver, By.cssSelector("body > div.container.container-body > form > div.comandos > button"), 10)) {
            driver.findElement(By.cssSelector("body > div.container.container-body > form > div.comandos > button")).click();
        }
    }

    private static boolean verificarErro() {
        if (foiEncontradoElementos(driver, By.cssSelector("div[id^='jconfirm-box'] > div"), 3)) {
            System.out.println("Data de serviço não encontrada");
            return true;
        }
        if (foiEncontradoElementos(driver, By.cssSelector("body > div.container.container-body > div.alert-warning.alert"), 3)) {
            System.out.println("Erro de preechimento de informações");
            return true;
        }
        return false;
    }

    public static void renomearDownload(String caminhoPdf) {

        String pastaDownload = CAMINHO_ROBO;

        File dir = new File(pastaDownload);
        File[] arquivos = dir.listFiles(File::isFile);

        if (arquivos == null || arquivos.length == 0) {
            System.out.println("Nenhum arquivo encontrado na pasta.");
            return;
        }

        File ultimoArquivo = arquivos[0];
        for (File arquivo : arquivos) {
            if (arquivo.getName().contains("PDF") || arquivo.getName().contains("XML")) {
                System.out.println("Arquivo errado");
                continue;
            }
            if (arquivo.lastModified() > ultimoArquivo.lastModified()) {
                ultimoArquivo = arquivo;
            }
        }
        File destino = new File(caminhoPdf);
        try {
            Files.move(ultimoArquivo.toPath(), destino.toPath(), StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Arquivo renomeado com sucesso para: " + destino.getName());
        } catch (IOException e) {
            System.err.println("Erro ao renomear o arquivo: " + e.getMessage());
        }
    }

    private static void baixarArquivo(String cssSelector) throws InterruptedException {
        if (foiEncontradoElementos(driver, By.cssSelector(cssSelector))) {
            driver.findElement(By.cssSelector(cssSelector)).click();
            Thread.sleep(10000);
        }
    }

    public static boolean baixarExtrato(String caminhoArquivo, String cssSelector) throws InterruptedException {

        baixarArquivo(cssSelector);
        Thread.sleep(5000);

        if (new File(caminhoArquivo).exists()) {
            System.out.println("Arquivo " + caminhoArquivo + " Baixado com sucesso.");
            Thread.sleep(1000);
            return true;
        }

        Thread.sleep(1000);
        return false;
    }

    private static void fazerEmissao() throws InterruptedException, IOException {

        for (String demonstrativo : listaConsultaNFeDemonst.keySet()) {
            driver.navigate().to("https://www.nfse.gov.br/EmissorNacional/DPS/Pessoas");

            List<String> dados = new ArrayList<>();
            String dataServiço = listaConsultaNFeDemonst.get(demonstrativo).get(0);
            String cnpj = listaConsultaNFeDemonst.get(demonstrativo).get(1);
            String discriminacao = listaConsultaNFeDemonst.get(demonstrativo).get(2);
            String valor = listaConsultaNFeDemonst.get(demonstrativo).get(3);
            String issqnAliquota = listaConsultaNFeDemonst.get(demonstrativo).get(4);
            String aliquotaSimplesNacional = listaConsultaNFeDemonst.get(demonstrativo).get(5);

            if (!preecherDadosPessoas(dataServiço, cnpj)) {
                System.out.println("Não conseguiu preencher dados da primeira parte");
                continue;
            }

            if (!preencherDadosServico(discriminacao)) {
                System.out.println("Não conseguiu preencher dados da segunda parte");
                continue;
            }

            if (!preecherDadosValores(valor, issqnAliquota, aliquotaSimplesNacional)) {
                System.out.println("Não conseguiu preencher dados da terceira parte");
                continue;
            }

            if (foiEncontradoElementos(driver, By.cssSelector("#btnProsseguir"))) {
                driver.findElement(By.cssSelector("#btnProsseguir")).click();
            }
            if (foiEncontradoElementos(driver, By.cssSelector("body > div.container.container-body > div.alert-warning.alert"), 3)) {
                System.out.println("Erro ao emitir nota: Informação faltante ou errada");
                continue;
            }

            if (foiEncontradoElementos(driver, By.cssSelector("body > div.container.container-body > div.pnlCollapse > div > dl > dd:nth-child(2)"), 10)) {

                String chave = driver.findElement(By.cssSelector("body > div.container.container-body > div.pnlCollapse > div > dl > dd:nth-child(2)")).getText().trim();
                String caminhoPDF_NFE = CAMINHO_ROBO + "//" + chave + ".pdf";
                String caminhoXML_NFE = CAMINHO_ROBO + "//" + chave + ".xml";

                if (!baixarExtrato(caminhoPDF_NFE, "#btnDownloadDANFSE")) {
                    System.out.println("Erro ao baixar PDF");
                    continue;
                }

                PDDocument document = PDDocument.load(new File(caminhoPDF_NFE));
                PDFTextStripper stripper = new PDFTextStripper();
                String texto = stripper.getText(document);
                document.close();

                String numeroNfs = extrairValor(texto, "Número da NFS-e");
                String numeroDps = extrairValor(texto, "Número da DPS");

                caminhoPDF_NFE = CAMINHO_ROBO + "//NFE-PDF-" + numeroDps + "-" + numeroNfs + ".pdf";
                renomearDownload(caminhoPDF_NFE);


                if (!baixarExtrato(caminhoXML_NFE, "#btnDownloadXml")) {
                    System.out.println("Erro ao baixar XML");
                    continue;
                }

                caminhoXML_NFE = CAMINHO_ROBO + "//NFE-XML-" + numeroDps + "-" + numeroNfs + ".xml";
                renomearDownload(caminhoXML_NFE);

                dados.add(numeroNfs);
                dados.add(numeroDps);
                dados.add(caminhoPDF_NFE);
                dados.add(caminhoXML_NFE);
                listaDadosNFeAtualizada.put(demonstrativo, dados);

            } else {
                System.out.println("Pagina de emissão não carregou");
            }
        }
    }

    private static String extrairValor(String texto, String chave) {
        int index = texto.indexOf(chave);
        if (index == -1) return null;

        String depois = texto.substring(index + chave.length()).trim();

        String valor = depois.split("\n")[0].trim();

        return valor;
    }


    private static void logoff() throws InterruptedException {
        driver.navigate().to("https://www.nfse.gov.br/EmissorNacional/Dashboard");
        System.out.println("Tentando deslogar...");
        if (foiEncontradoElementos(driver, By.cssSelector("#navbar > ul > li.dropdown.perfil > a > div"))) {
            driver.findElement(By.cssSelector("#navbar > ul > li.dropdown.perfil > a > div")).click();
            Thread.sleep(500);
            driver.findElement(By.cssSelector("#navbar > ul > li.dropdown.perfil > ul > li:nth-child(2) > a")).click();
            if (foiEncontradoElementos(driver, By.cssSelector("body > section > div > div > div.login-box-header > h1"), 10)) {
                System.out.println("Deslogado com sucesso");
            }
        }
    }

    private static void atualizaDados(Map<String, List<String>> listaDadosNFeDemonst) throws IOException {
        System.out.println("=================================================================================");
        boolean dadosInseridos;
        System.out.println("Preparando para atualizar dados!");
        int sizeLista = listaDadosNFeDemonst.size();
        System.out.println("tam Lista Dem:  " + sizeLista);

        if (sizeLista > 0) {
            for (String demonstrativo : listaDadosNFeDemonst.keySet()) {

                List<String> listaDados = listaDadosNFeDemonst.get(demonstrativo);
                System.out.println("Atualizar Demonstrativo " + demonstrativo);
                System.out.println("tamanho da lista:" + listaDados.size());
                String nrNFE = listaDados.get(0);
                String nrDPS = listaDados.get(1);
                String caminhoPdf = listaDados.get(2);
                String caminhoXml = listaDados.get(3);
                System.out.println("Dados: " + demonstrativo + ", " + nrNFE + ", " + caminhoPdf + ", " + caminhoXml);
                dadosInseridos = controller.atualizaDados(demonstrativo, nrNFE, nrDPS, caminhoPdf, caminhoXml);
                mostrarProcesso(nrNFE, demonstrativo, false, null, dadosInseridos);

                if (dadosInseridos) {
                    dadosAtualizados.put(demonstrativo, listaDados);
                } else {
                    System.out.println("ERRO AO ATUALIZAR DADOS DA NFE: " + demonstrativo);
                    dadosAtualizados.put(demonstrativo, Arrays.asList("Erro ao atualizar elaboração da NFE " + demonstrativo));
                }

                System.out.println("dadosInseridos: " + dadosInseridos);
                System.out.println("--------------------------------------------------------------");
            }
        }
    }

    public static void atualizarAutomacaoLog(int idAutomacao, int idTarefa, Date dataInicio, Date dataFim, Date dataMaquina) throws InterruptedException {
        String dtInicio = "";
        String dtFim = "";
        if (dataInicio != null) {
            dtInicio = dateTimeToString(dataInicio);
        }
        if (dataFim != null) {
            dtFim = dateTimeToString(dataFim);
        }
        String dtMaquina = dateTimeToString(dataMaquina);

        boolean atualizou;
        System.out.println("------------------------------------------------");
        System.out.println("id Automacao: " + idAutomacao);
        System.out.println("id Tarefa: " + idTarefa);
        System.out.println("Data inicio: " + dtInicio);
        System.out.println("Data fim: " + dtFim);
        System.out.println("Data maquina: " + dtMaquina);
        System.out.println("------------------------------------------------");

        atualizou = controller.atualizarAutomacaoLog(idAutomacao, idTarefa, dtInicio, dtFim, dtMaquina);
        Thread.sleep(1000);

        System.out.println("atualizou a tabela de log: " + atualizou);

    }

    public static void elaborarNFE() throws InterruptedException, AWTException, IOException {

        try {
            if (inicializarConexao()) {
                atualizarAutomacaoLog(244, 282, dataInicio, dataFim, dataMaquina);
                desconectarBD();
            }

            if (inicializarConexao()) {
                buscarDados();
                desconectarBD();
            }
            dataInicio = new Date();

            if (inicializarConexao()) {
                atualizarAutomacaoLog(244, 282, dataInicio, dataFim, dataMaquina);
                desconectarBD();
            }

            if (!listaConsultaNFeDemonst.isEmpty()) {
                abrirNavegadorWeb();
                if (login()) {
                    fazerEmissao();
                    logoff();
                    driver.quit();
                }

            }
        } catch (Exception e) {
            System.out.println("DEU ERRO!!!");
            e.printStackTrace();
            String imgErro = salvarImagem(CAMINHO_ROBO);
            String arqErro = criarArqErro(e, CAMINHO_ROBO);
            deuErro = true;
            if (driver != null) {
                Thread.sleep(3000);
                driver.quit();
            }
            mostrarProcesso(null, null, false, "<span style='color:red'>ERRO NA EXECUÇÃO DO ROBOT</span>", null);
            if (inicializarConexao()) {
                controller.enviarMensagemErroResult("ElaboraNFE", arqErro, imgErro, null);
                desconectarBD();
            }
        }

        if (!listaDadosNFeAtualizada.isEmpty()) {
            if (inicializarConexao()) {
                atualizaDados(listaDadosNFeAtualizada);
                desconectarBD();
            }
        }
        dataFim = new Date();

        if (!listaDadosNFeAtualizada.isEmpty()) {
            dataInicio = new Date();
            dataFim = dataInicio;
        }

        if (!listaDadosNFeAtualizada.isEmpty()) {
            dataFim = dataInicio;
        }

        if (!deuErro && inicializarConexao()) {
            atualizarAutomacaoLog(244, 282, dataInicio, dataFim, dataMaquina);
            desconectarBD();
        }

        gerarRelatorioLog("ElaboraNFE", dataMaquina, dataInicio, dataFim, CAMINHO_RELATORIO, dadosAtualizados);
        Thread.sleep(2000);
        fecharDialog();
    }
}
