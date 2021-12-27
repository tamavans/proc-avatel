/**
 * Parámetros en GS_PARAM
 * 
 * FTP_XTRA_U
 * FTP_XTRA_P
 * FTP_SERVER_XTRA - Directorio donde se encuentra los cdr en el servidor de Xtra
 * FTP_XTRA_SPLIT
 * 
 * Código de carrier = 99
 * Código de llamada = 10
 */

package es.gossan.proc.avatel;


import es.gossan.proc.utils.Constantes;

import java.io.*;
import java.sql.*;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Vector;


public class FtpCdrsAvatelOMVReinttro {

    public FtpCdrsAvatelOMVReinttro() {
        // TODO Auto-generated constructor stub
    }

    class cRegistro {

        public Timestamp sFecha = null;
        public String sOrigen = null;
        public String sDestino = null;
        public String sDuracion = "000000";
        public String sNRN = "X";
        public String sHora = null;
        public String sDesDestino = null;

        public double dPrecio;
        public String sPeriodo = "88888";
        public double dKb = 0.0;
        public long sDuracion2;
        public String sId = null;
        public long lCodAbonado = 0;
        public long lCodCliente = 0;
        public String sPaisOrigen = "";
        public int iCodTipllamada = 0;
        public String sTipLlamada;
        public String sBandaCosteDestino;
        public String sTipLlamadaTraducido;
        public Timestamp dChargestoptime;
        public String B_OfferName_1;

    }

    public void getListing(String strConexionOra, String s1, String sConexion) {


        try {

            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
            Connection conn;
            conn = DriverManager.getConnection(strConexionOra);
            conn.setAutoCommit(true);

            String sLinea;

            DateFormat dtT = new SimpleDateFormat("hh:mm:ss");
            String sFranHoraDefault = "3";

            PreparedStatement pstmtAbo = conn.prepareStatement(
                    "SELECT * FROM BI_ABONADOS WHERE TXT_TERMINAL =? and fec_desde <= ? and (fec_HASTA >= ? or fec_HASTA is null ) ");

            PreparedStatement pstmtInsRallamada = conn.prepareStatement(
                    "INSERT INTO RA_LLAMADA ( NUM_LLAMANTE, NUM_LLAMADO, FEC_INILLAMADA, DUR_LLAMADA, COD_PERIODO, COD_PROVINCIAORI, COD_DISTRITORI, COD_ABONADO, COD_CLIENTE, COD_PROVINCIADES, COD_DISTRITODES, DES_DESTINO, IMP_VENTA, IMP_COSTE, IMP_NETO, FEC_HASTALLAM, NUM_BLOQUE, COD_FRANJAHORARIA, COD_NRN,DUR_LLAMADA2,COD_CARRIER,b_uniquerecordidentifier,TXT_PAISORIGEN,COD_TARIFA,COD_TIPLLAMADA,TXT_TIPOLLAMADA,FEC_FINLLAMADA,TXT_DESCUENTOOMV,TIE_INILLAMADA,FEC_TASACION) "// B_OfferName_1
                            + "VALUES ( ?,? ,? , ?, ?, NULL,NULL,?, ?, NULL   ,NULL ,? ,?,? ,? , SYSDATE," + "-1," + sFranHoraDefault
                            + ",NULL,? ,?,?,?,?,?, ?,?,?,'000000',SYSDATE)");
            PreparedStatement pstmtInsRallamadaErr = conn.prepareStatement(
                    "INSERT INTO RA_LLAMADA_CONGELADAS ( NUM_LLAMANTE, NUM_LLAMADO, FEC_INILLAMADA, DUR_LLAMADA, COD_PERIODO, COD_PROVINCIAORI, COD_DISTRITORI, COD_ABONADO, COD_CLIENTE, COD_PROVINCIADES, COD_DISTRITODES, DES_DESTINO, IMP_VENTA, IMP_COSTE, IMP_NETO, FEC_HASTALLAM, NUM_BLOQUE, COD_FRANJAHORARIA, COD_NRN,DUR_LLAMADA2,COD_CARRIER,b_uniquerecordidentifier,TXT_PAISORIGEN,COD_TARIFA,COD_TIPLLAMADA,TXT_TIPOLLAMADA,FEC_FINLLAMADA,TXT_DESCUENTOOMV) "
                            + "VALUES ( ?,? ,? , ?, ?, NULL,NULL,?, ?, NULL   ,NULL ,? ,?,? ,? , SYSDATE," + "-1," + sFranHoraDefault
                            + ",NULL,? ,?,?,?,?,?, ?,?,?)");
            PreparedStatement pstPeri = conn.prepareStatement(
                    "SELECT COD_PERIODO,to_char(fec_desde,'J') FROM BI_PERIODOS where cod_ciclo=? and fec_desde_movil<=? and ?<=fec_hasta_movil");

            PreparedStatement pstPeriCli = conn.prepareStatement(
                    "SELECT COD_PERIODO,to_char(fec_desde,'J') FROM BI_CLIENTES where cod_cliente=? and ind_facturado=0 order by fec_desde");
            PreparedStatement pstAnomaDEL = conn.prepareStatement("delete RA_LLAMADA_CONGELADAS where B_UNIQUERECORDIDENTIFIER = ?");

            PreparedStatement pstmtUps = conn.prepareStatement(
                    "UPDATE RA_ACUMULADO SET NUM_SEGUNDOS = NUM_SEGUNDOS + TO_CHAR(TO_DATE(?, 'HH24MISS'), 'SSSSS'), IMP_LLAMADA = IMP_LLAMADA + ?, DUR_LLAMADA2 = DUR_LLAMADA2 + ?, NUM_LLAMADAS = NUM_LLAMADAS + ?, NUM_CONEXIONES = NUM_CONEXIONES + ? WHERE COD_ABONADO = ? AND COD_PERIODO = ? AND COD_OPERADOR = ? AND COD_TIPLLAMADA = ?"
                            + " AND COD_FRANCONS = 1 AND COD_FRANHORASOC = " + sFranHoraDefault
                            + " AND TIP_MINUTO = 'N' AND NUM_FACTINTERNO = 0 AND COD_CLIENTE=?");
            PreparedStatement pstmtAcu = conn.prepareStatement(
                    "INSERT INTO RA_ACUMULADO (COD_ABONADO, COD_PERIODO, COD_TIPLLAMADA, COD_FRANCONS, COD_FRANHORASOC,TIP_MINUTO, NUM_FACTINTERNO, COD_CLIENTE, NUM_LLAMADAS, NUM_SEGUNDOS, IMP_LLAMADA,DUR_LLAMADA2,NUM_CONEXIONES,COD_OPERADOR) VALUES (?,?,"
                            + "?,1," + sFranHoraDefault + ",'N',0,?,?,TO_CHAR(TO_DATE(?,'HH24MISS'),'SSSSS'),?,?,?,?)");

            PreparedStatement pstGetLlamadas = conn.prepareStatement("select * from ra_llamada where B_UNIQUERECORDIDENTIFIER=?");

            PreparedStatement pstLlamadasUpdate = conn
                    .prepareStatement("update ra_llamada set imp_neto=?, imp_venta=?, imp_coste=?, des_destino=? where  B_UNIQUERECORDIDENTIFIER=?");
            PreparedStatement pstLlamadasDelete = conn.prepareStatement("delete ra_llamada where  B_UNIQUERECORDIDENTIFIER=?");

            PreparedStatement pstAcumladosUpateTarif = conn.prepareStatement(
                    "UPDATE RA_ACUMULADO SET  IMP_LLAMADA = IMP_LLAMADA + ?,DUR_LLAMADA2 = DUR_LLAMADA2 - ?, NUM_LLAMADAS = NUM_LLAMADAS - ?, NUM_CONEXIONES = NUM_CONEXIONES - ?, NUM_SEGUNDOS=NUM_SEGUNDOS-?   WHERE COD_ABONADO = ? AND COD_PERIODO = ? AND COD_OPERADOR = 35 AND COD_TIPLLAMADA = ? "
                            + " AND COD_FRANCONS = 1 AND COD_FRANHORASOC = 3 " + " AND TIP_MINUTO = 'N' AND NUM_FACTINTERNO = 0 AND COD_CLIENTE=?");

            PreparedStatement pstComproba = conn.prepareStatement("select ind_facturado from bi_clientes where cod_cliente=? and cod_periodo=? ");

            System.out.println("Connection established.");
            System.out.println("Crating SFTP Channel.");

            PreparedStatement pstSelect = conn.prepareStatement("Select * from ra_llamada_congeladas");
            ResultSet rs= pstSelect.executeQuery();
            while (rs.next())
            {
                cRegistro oRegistro = new cRegistro();
                oRegistro.sId = rs.getString("b_uniquerecordidentifier");
                oRegistro.lCodAbonado = rs.getInt("cod_abonado");
                oRegistro.lCodCliente = rs.getInt("COD_CLIENTE");
                oRegistro.sDuracion = rs.getString("DUR_LLAMADA");
                oRegistro.sDuracion2 = rs.getInt("DUR_LLAMADA2");

                oRegistro.iCodTipllamada = rs.getInt("COD_TIPLLAMADA");

                oRegistro.sOrigen = rs.getString("NUM_LLAMANTE");
                oRegistro.sDestino = rs.getString("NUM_LLAMADO");

                oRegistro.sFecha = rs.getTimestamp("FEC_INILLAMADA");

                oRegistro.sDesDestino = rs.getString("DES_DESTINO");
                oRegistro.sPaisOrigen = rs.getString("TXT_PAISORIGEN");


                oRegistro.dPrecio = rs.getDouble("IMP_NETO");
                //COD_TARIFA,COD_TIPLLAMADA,TXT_TIPOLLAMADA,FEC_FINLLAMADA,TXT_DESCUENTOOMV,TIE_INILLAMADA,FEC_TASACION
                oRegistro.sBandaCosteDestino = rs.getString("COD_TARIFA");
                oRegistro.iCodTipllamada = rs.getInt("COD_TIPLLAMADA");


                oRegistro.sTipLlamadaTraducido = rs.getString("TXT_TIPOLLAMADA");
                oRegistro.dChargestoptime = rs.getTimestamp("FEC_FINLLAMADA");
                oRegistro.B_OfferName_1 = rs.getString("TXT_DESCUENTOOMV");

                pstmtAbo.setString(1, oRegistro.sOrigen);
                pstmtAbo.setTimestamp(2, oRegistro.sFecha);
                pstmtAbo.setTimestamp(3, oRegistro.sFecha);
                ResultSet rsAbo = pstmtAbo.executeQuery();
                long lCodAbonado=0;
                String sPeriodo="88888";
                int sw = 0;
                while (rsAbo.next()) {

                     lCodAbonado = rsAbo.getLong("COD_ABONADO");
                    long lCodCliente = rsAbo.getLong("COD_CLIENTE");
                    pstPeri.setInt(1, rsAbo.getInt("cod_ciclo"));
                    pstPeri.setTimestamp(2, rs.getTimestamp("FEC_INILLAMADA"));
                    pstPeri.setTimestamp(3, rs.getTimestamp("FEC_INILLAMADA"));
                    ResultSet rsP = pstPeri.executeQuery();
                    long lFechaDesde = 0;
                    if (rsP.next()) {
                        sPeriodo = rsP.getString(1);
                        lFechaDesde = rsP.getLong(2);
                    }
                    rsP.close();

                    pstPeriCli.setInt(1, rsAbo.getInt("COD_CLIENTE"));
                    ResultSet rsPeriCli = pstPeriCli.executeQuery();
                    boolean swF = true;
                    while (rsPeriCli.next() && swF) {
                        if (!rsPeriCli.getString("COD_PERIODO").equals(sPeriodo)) {

                            if (lFechaDesde < rsPeriCli.getLong(2)) {
                                sPeriodo = rsPeriCli.getString(1);
                                swF = false;
                            }
                        } else
                            swF = false;
                    }
                    rsPeriCli.close();


                }
                rsAbo.close();

                if (sPeriodo.equals("88888") || lCodAbonado == 0) {

                }
                else {
                    LlamarLLamadaYacum( oRegistro,  pstmtInsRallamada,  pstmtUps,  pstmtAcu);
                }
            }
            rs.close();
            pstSelect.close();


        } catch (Exception a) {
            a.printStackTrace();

        }
    }



    private int LlamarLLamadaYacum(cRegistro oRegistro, PreparedStatement pstmtInsRallamada, PreparedStatement pstmtUps, PreparedStatement pstmtAcu) {
        // TODO Auto-generated method stub
        try {
            System.out.println("Entras");
            if (oRegistro.sDestino == null || oRegistro.sDestino.equals(""))
                oRegistro.sDestino = " ";

            pstmtInsRallamada.setString(1, oRegistro.sOrigen);
            pstmtInsRallamada.setString(2, oRegistro.sDestino);
            pstmtInsRallamada.setTimestamp(3, oRegistro.sFecha);

            pstmtInsRallamada.setString(4, oRegistro.sDuracion);
            pstmtInsRallamada.setString(5, oRegistro.sPeriodo);
            pstmtInsRallamada.setLong(6, oRegistro.lCodAbonado);
            pstmtInsRallamada.setLong(7, oRegistro.lCodCliente);

            pstmtInsRallamada.setString(8, oRegistro.sDesDestino);

            if (oRegistro.iCodTipllamada == 8)
                pstmtInsRallamada.setString(8, oRegistro.sTipLlamada);

            pstmtInsRallamada.setDouble(9, oRegistro.dPrecio);
            pstmtInsRallamada.setDouble(10, oRegistro.dPrecio);
            pstmtInsRallamada.setDouble(11, oRegistro.dPrecio);
            pstmtInsRallamada.setLong(12, oRegistro.sDuracion2);
            pstmtInsRallamada.setString(13, "35");
            pstmtInsRallamada.setString(14, oRegistro.sId);
            pstmtInsRallamada.setString(15, oRegistro.sPaisOrigen);
            if (oRegistro.sBandaCosteDestino != null && oRegistro.sBandaCosteDestino.length() > 1)
                pstmtInsRallamada.setString(16, oRegistro.sBandaCosteDestino); // Tarifa
            else
                pstmtInsRallamada.setString(16, "OMV"); // Tarifa

            pstmtInsRallamada.setInt(17, oRegistro.iCodTipllamada); //

            pstmtInsRallamada.setString(18, oRegistro.sTipLlamadaTraducido);
            pstmtInsRallamada.setTimestamp(19, oRegistro.dChargestoptime);
            pstmtInsRallamada.setString(20, oRegistro.B_OfferName_1);

            int i = pstmtInsRallamada.executeUpdate();

            //
            // RA_ACUMULADOS
            //
            // Llamada de datos
            if (oRegistro.iCodTipllamada == 8 || oRegistro.iCodTipllamada == 10) {
                pstmtUps.setInt(1, 0);
                pstmtUps.setInt(4, 0);
                pstmtUps.setInt(5, 1);
            } else {
                pstmtUps.setString(1, oRegistro.sDuracion);
                pstmtUps.setInt(4, 1);
                pstmtUps.setInt(5, 0);
            }

            pstmtUps.setDouble(2, oRegistro.dPrecio);
            pstmtUps.setLong(3, oRegistro.sDuracion2);

            pstmtUps.setLong(6, oRegistro.lCodAbonado);
            pstmtUps.setString(7, oRegistro.sPeriodo);
            pstmtUps.setString(8, "35");
            pstmtUps.setInt(9, oRegistro.iCodTipllamada);
            pstmtUps.setLong(10, oRegistro.lCodCliente);

            int iNum = pstmtUps.executeUpdate();

            if (iNum == 0) {
                pstmtAcu.setLong(1, oRegistro.lCodAbonado);
                pstmtAcu.setString(2, oRegistro.sPeriodo);
                pstmtAcu.setInt(3, oRegistro.iCodTipllamada);
                pstmtAcu.setLong(4, oRegistro.lCodCliente);

                if (oRegistro.iCodTipllamada == 8 || oRegistro.iCodTipllamada == 10) {
                    pstmtAcu.setInt(5, 0);
                    pstmtAcu.setInt(6, 0);
                    pstmtAcu.setLong(8, oRegistro.sDuracion2);
                    pstmtAcu.setInt(9, 1);
                } else {
                    pstmtAcu.setInt(5, 1);
                    pstmtAcu.setString(6, oRegistro.sDuracion);
                    pstmtAcu.setLong(8, oRegistro.sDuracion2);
                    pstmtAcu.setInt(9, 0);
                }

                pstmtAcu.setDouble(7, oRegistro.dPrecio);

                pstmtAcu.setString(10, "35");

                pstmtAcu.executeUpdate();
            }

        } catch (SQLException a) {

            System.out.println(oRegistro.sOrigen + ";" + oRegistro.sDestino + ";" + oRegistro.sFecha + ";" + oRegistro.sHora + ";"
                    + oRegistro.sDuracion + ";" + oRegistro.sDesDestino + ";" + oRegistro.dPrecio + " " + a.getErrorCode());
            a.printStackTrace();
            return 0; // Error
        }
        return 1; // Correcto
    }



    public static void main(String args[]) throws Exception {

        System.out.println("PArametros URL-JDBC COD_CONEXION  Cod_pEPRIODO");
        System.out.println("URL-JDBC URL COMPLETA");
        System.out.println("COD_CONEXION COdigo que referencia en GS_PARAM ej FTP_XTRA_U1 conexion 1..n ");
        FtpCdrsAvatelOMVReinttro oFtpCdrs = new FtpCdrsAvatelOMVReinttro();
        try {
            oFtpCdrs.getListing(args[0], args[2], args[1]);
        } catch (ArrayIndexOutOfBoundsException a) {
            oFtpCdrs.getListing(args[0], null, args[1]);
        }

    }
}
