/*
 * Classe efetua as operações relacionadas ao banco de dados
 */
package dao;

import util.BDUtils;

import java.io.IOException;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * @author Sisco
 */
public class Dao {
    public Connection conexao;

    public Dao(Connection c){
        conexao = c;
    }

    public ResultSet buscarDadosNFe() {
        Statement st;
        ResultSet rs = null;
        
        try{
            st = this.conexao.createStatement();
            if(st!=null)
                rs = st.executeQuery("SELECT * FROM VIEW_GERA_NFE_EMPRESA A, LISTA_GERAR_NFE_TEMP B WHERE A.NR_DEMONSTRATIVO = B.NR_DEMONSTRATIVO");
            
            return rs;            
        }catch(SQLException e){
           e.printStackTrace();
        }
        return null;
    }   
    
    public int atualizaDados(String demonstrativo, String nrNFE, String nrDPS, String caminhoPdf, String caminhoXml) throws IOException{
        String chamada = "{call ATUAL_NFE_EMPRESA(?, ?, ?, ?, ?)}";
        System.out.println(chamada);  

        int nrNota =  Integer.parseInt(nrNFE);
        int dpsNota =  Integer.parseInt(nrDPS);

        Blob blobPdf = null;
        Blob blobXml = null;
        BDUtils bdUtils = new BDUtils();
        
        try{            
            if(caminhoPdf != null){
                blobPdf = bdUtils.converterPdfBlob(caminhoPdf, conexao);
                System.out.println("Tamanaho do Blob Pdf: " + (blobPdf.length()));
            }
            if(caminhoXml != null){
                blobXml = bdUtils.converterPdfBlob(caminhoXml, conexao);
                System.out.println("Tamanaho do Blob Xml: " + (blobXml.length()));
            }
            CallableStatement callableSt = conexao.prepareCall(chamada);
            callableSt.setInt(1, Integer.parseInt(demonstrativo));
            callableSt.setInt(2, nrNota);
            callableSt.setInt(3, dpsNota);
            callableSt.setBlob(4, blobPdf);
            callableSt.setBlob(5, blobXml);
            
            return callableSt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int atualizarAutomacaoLog(int idAutomacao, int idTarefa, String dtInicio, String dtFim, String dtMaquina){
        BDUtils bdUtils = new BDUtils();
        return bdUtils.atualizarAutomacaoLog(conexao, idAutomacao, idTarefa, dtInicio, dtFim, dtMaquina);
    }
    public int enviarMensagemErroResult(String nomeRobo, String caminhoArqErro, String caminhoImg, String caminhoHTML) {
        BDUtils bdUtils = new BDUtils();
        return bdUtils.enviarMensagemErroResult(nomeRobo, caminhoArqErro, caminhoImg, caminhoHTML, conexao);
    }
}
