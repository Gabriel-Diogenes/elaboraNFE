/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package controller;

import dao.Dao;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author Sisco
 */
public class Controller {
    private ResultSet result;
    private Map<String,List<String>> listaDadosItemNfe = new HashMap<String,List<String>>();
    private Dao dao;
 
    public Controller(Connection connect) {
        dao = new Dao(connect);
    }
   
    public Map<String, List<String>> buscarDados() throws SQLException {
       System.out.println("==============================================================================");
       System.out.println("BUSCAR DADOS DA VIEW");
       System.out.println("Entrou na consulta do dados");
       
       result = dao.buscarDadosNFe();
       
       if(result != null){
               while(result.next()){ 
                    List<String> listaDados = new ArrayList<String>();
                    String demonstrativo = result.getString("NR_DEMONSTRATIVO");
                    String dataServicos = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
                    String cnpj = result.getString("CNPJ_CLIENTE");
                    String discriminacao = result.getString("DISCRIMINACAO");
                    String valor = result.getString("VALOR_NOTA");
                    String issqnAliquota = result.getString("ALIQUOTA_ISSQN");
                    String aliquotaSimplesNacional = result.getString("ALIQUOTA_SIMP_NAC");

                    listaDados.add(dataServicos);
                    listaDados.add(cnpj);
                    listaDados.add(discriminacao);
                    listaDados.add(valor);
                    listaDados.add(issqnAliquota);
                    listaDados.add(aliquotaSimplesNacional);

                    System.out.println(" DEMONSTRATIVO: " + demonstrativo + "\t CNPJ: "+ cnpj +"\t VALOR_NOTA: "+ valor);

                    listaDadosItemNfe.put(demonstrativo,listaDados);                   
              }
                    //DADOS PARA TESTE
//           List<String> Listateste = new ArrayList<>();
//           Listateste.add("12/11/2025");
//           Listateste.add("36448137000150");
//           Listateste.add("Serviços de desenvolvimento de software");
//           Listateste.add("1293,3");
//           Listateste.add("2,00");
//           Listateste.add("15.69");
//           String demonstrativo = "123";
//           listaDadosItemNfe.put(demonstrativo, Listateste);
         }
       
       System.out.println("==============================================================================");
       return listaDadosItemNfe;
    }

    public boolean atualizaDados(String demonstrativo, String nrNFE, String nrDPS, String caminhoPdf, String caminhoXml) throws IOException{
        return dao.atualizaDados(demonstrativo, nrNFE, nrDPS, caminhoPdf, caminhoXml)==1;
    }

    public boolean atualizarAutomacaoLog(int idAutomacao, int idTarefa, String dtInicio, String dtFim, String dtMaquina) {
        System.out.println("Chamou a função do Controlador atualizaDados()");
        return dao.atualizarAutomacaoLog(idAutomacao, idTarefa, dtInicio, dtFim, dtMaquina) == 1;
    }
    public boolean enviarMensagemErroResult(String nomeRobot, String caminhoArqErro, String caminhoImg, String caminhoHTML){
        System.out.println("Chamou a função do Controlador enviarMensagemErroResult()");
        return dao.enviarMensagemErroResult(nomeRobot, caminhoArqErro, caminhoImg, caminhoHTML) == 1;
    }
}
