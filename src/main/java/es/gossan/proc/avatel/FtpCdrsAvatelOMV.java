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

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Vector;
import java.util.zip.GZIPInputStream;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.Session;

import es.gossan.proc.utils.Constantes;

public class FtpCdrsAvatelOMV {

    public FtpCdrsAvatelOMV() {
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
        Session session = null;
        ChannelSftp sftpChannel = null;

        try {
            String sCodPeriodo = null;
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

            JSch jsch = new JSch();

            // session = jsch.getSession("gossan_omv", "10.45.100.115", 22);
            // session.setPassword("0lNnSl50poD23pVRFYM");

            // session = jsch.getSession("gossan_omv", "10.45.100.115", 22);
            // session.setPassword("0lNnSl50poD23pVRFYM");

            session = jsch.getSession(Constantes.getPropiedad(conn, "FTP_AVATELOMV_U" + sConexion),
                    Constantes.getPropiedad(conn, "FTP_AVATELOMV_S" + sConexion), 22);
            session.setPassword(Constantes.getPropiedad(conn, "FTP_AVATELOMV_P" + sConexion));

            System.out.println("[" + Constantes.getPropiedad(conn, "FTP_AVATELOMV_S" + sConexion) + "]["
                    + Constantes.getPropiedad(conn, "FTP_AVATELOMV_U" + sConexion) + "]["
                    + Constantes.getPropiedad(conn, "FTP_AVATELOMV_P" + sConexion) + "]");
            session.setConfig("StrictHostKeyChecking", "no");
            System.out.println("Establishing Connection...");
            try {
                session.connect();
            } catch (com.jcraft.jsch.JSchException aa) {
                aa.printStackTrace();
                session.disconnect();
                return;
            }
            System.out.println("Connection established.");
            System.out.println("Crating SFTP Channel.");
            sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            sftpChannel.lcd(Constantes.getPropiedad(conn, "FTP_AVATELOMV_PWD" + sConexion));
            sftpChannel.cd("/Pendientes_Tarificacion");

            Vector<ChannelSftp.LsEntry> files = sftpChannel.ls("*");
            for (ChannelSftp.LsEntry file : files) {
                sftpChannel.get(file.getFilename(), file.getFilename());
                sftpChannel.rename(file.getFilename(), "/Procesados/" + file.getFilename());
                procesaFicheroT(sftpChannel.lpwd() + "/" + file.getFilename(), pstmtAbo, pstPeri, pstPeriCli, pstAnomaDEL, pstmtInsRallamadaErr,
                        pstmtInsRallamada, pstmtUps, pstmtAcu);
            }

            // Pendientes_Retarificacion
            sftpChannel.cd("/Pendientes_Retarificacion");
            files = sftpChannel.ls("*");
            for (ChannelSftp.LsEntry file : files) {
                sftpChannel.get(file.getFilename(), file.getFilename());
                sftpChannel.rename(file.getFilename(), "/Procesados/R" + file.getFilename());
                procesaFicheroR(sftpChannel.lpwd() + "/" + file.getFilename(), pstGetLlamadas, pstLlamadasUpdate, pstAcumladosUpateTarif, pstAnomaDEL,
                        pstmtInsRallamadaErr);
                // sftpChannel.rename(file.getFilename(), "/Procesados/" + file.getFilename());
            }

            // Pendientes_Destarificacion
            sftpChannel.cd("/Pendientes_Destarificacion");
            files = sftpChannel.ls("*");
            for (ChannelSftp.LsEntry file : files) {
                sftpChannel.get(file.getFilename(), file.getFilename());
                sftpChannel.rename(file.getFilename(), "/Procesados/D" + file.getFilename());
                procesaFicheroD(sftpChannel.lpwd() + "/" + file.getFilename(), pstGetLlamadas, pstLlamadasDelete, pstAcumladosUpateTarif, pstAnomaDEL,
                        pstComproba);
            }

            sftpChannel.disconnect();
            session.disconnect();

        } catch (Exception a) {
            a.printStackTrace();
            sftpChannel.disconnect();
            session.disconnect();
        }
    }

    private void procesaFicheroT(String sFichero, PreparedStatement pstmtAbo, PreparedStatement pstPeri, PreparedStatement pstPeriCli,
            PreparedStatement pstAnomaDEL, PreparedStatement pstmtInsRallamadaErr, PreparedStatement pstmtInsRallamada, PreparedStatement pstmtUps,
            PreparedStatement pstmtAcu) throws IOException, SQLException, ParseException {
        // TODO Auto-generated method stub

        File oFichero = new File(sFichero);
        FileInputStream fis = new FileInputStream(oFichero);
        GZIPInputStream gzis = new GZIPInputStream(fis);
        InputStreamReader reader2 = new InputStreamReader(gzis);
        BufferedReader brStdIn = new BufferedReader(reader2);
        // ajara
        String s;
        while ((s = brStdIn.readLine()) != null) {
            cRegistro oRegistro = new cRegistro();
            String[] oZalma = s.split(",");

            oRegistro.sId = oZalma[9];
            oRegistro.sDuracion = "000000";
            oRegistro.sDuracion2 = new Long(oZalma[6]);
            oRegistro.sTipLlamadaTraducido = oZalma[0];

            if (oRegistro.sTipLlamadaTraducido.equals("Datos nacional"))
                oRegistro.iCodTipllamada = 8;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada nacional"))
                oRegistro.iCodTipllamada = 4;
            else if (oRegistro.sTipLlamadaTraducido.equals("SMS nacional") || oRegistro.sTipLlamadaTraducido.equals("SMS internacional")
                    || oRegistro.sTipLlamadaTraducido.equals("SMS premium") || oRegistro.sTipLlamadaTraducido.equals("SMS roaming"))
                oRegistro.iCodTipllamada = 7;
            else if (oRegistro.sTipLlamadaTraducido.equals("Datos roaming"))
                oRegistro.iCodTipllamada = 10;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada recibida roaming")
                    || oRegistro.sTipLlamadaTraducido.equals("Llamada emitida roaming"))
                oRegistro.iCodTipllamada = 9;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada internacional"))
                oRegistro.iCodTipllamada = 3;
            else
                oRegistro.iCodTipllamada = 11;

            oRegistro.sOrigen = oZalma[1];
            oRegistro.sDestino = oZalma[2];
            DateFormat dtF = new SimpleDateFormat("yyyyMMddhhmmss");
            oRegistro.sFecha = new Timestamp(dtF.parse(oZalma[10]).getTime());

            oRegistro.sDesDestino = oZalma[4];
            oRegistro.sPaisOrigen = oZalma[3];

            oRegistro.sBandaCosteDestino = oZalma[5];

            oRegistro.dPrecio = new Double(oZalma[7]).doubleValue();
            oRegistro.dChargestoptime = new Timestamp(dtF.parse(oZalma[11]).getTime());

            oRegistro.B_OfferName_1 = oZalma[8];

            // System.out.println("["
            pstmtAbo.setString(1, oRegistro.sOrigen);
            pstmtAbo.setTimestamp(2, oRegistro.sFecha);
            pstmtAbo.setTimestamp(3, oRegistro.sFecha);
            ResultSet rsAbo = pstmtAbo.executeQuery();
            int sw = 0;
            while (rsAbo.next()) {
                oRegistro.lCodAbonado = rsAbo.getLong("COD_ABONADO");
                oRegistro.lCodCliente = rsAbo.getLong("COD_CLIENTE");
                pstPeri.setInt(1, rsAbo.getInt("cod_ciclo"));
                pstPeri.setTimestamp(2, oRegistro.sFecha);
                pstPeri.setTimestamp(3, oRegistro.sFecha);
                ResultSet rsP = pstPeri.executeQuery();
                long lFechaDesde = 0;
                if (rsP.next()) {
                    oRegistro.sPeriodo = rsP.getString(1);
                    lFechaDesde = rsP.getLong(2);
                }
                rsP.close();

                pstPeriCli.setInt(1, rsAbo.getInt("COD_CLIENTE"));
                ResultSet rsPeriCli = pstPeriCli.executeQuery();
                boolean swF = true;
                while (rsPeriCli.next() && swF) {
                    if (!rsPeriCli.getString("COD_PERIODO").equals(oRegistro.sPeriodo)) {
                        // System.out.println("PERIODO "+lFechaDesde+" "+rsPeriCli.getLong(2)+" "+oRegistro.sPeriodo+"
                        // "+rsPeriCli.getString(1));
                        if (lFechaDesde < rsPeriCli.getLong(2)) {
                            oRegistro.sPeriodo = rsPeriCli.getString(1);
                            swF = false;
                        }
                    } else
                        swF = false;
                }
                rsPeriCli.close();
            }

            if (oRegistro.sPeriodo.equals("88888") || oRegistro.lCodAbonado == 0) { // Si anomalia 98
                // No hay periodo o no hay
                // Insertar en Ra_anomalia, borrar y volver a insertar
                pstAnomaDEL.setString(1, oRegistro.sId);
                pstAnomaDEL.executeUpdate();

                pstmtInsRallamadaErr.setString(1, oRegistro.sOrigen);
                pstmtInsRallamadaErr.setString(2, oRegistro.sDestino);
                pstmtInsRallamadaErr.setTimestamp(3, oRegistro.sFecha);

                pstmtInsRallamadaErr.setString(4, oRegistro.sDuracion);
                pstmtInsRallamadaErr.setString(5, "0");
                pstmtInsRallamadaErr.setLong(6, -1);
                pstmtInsRallamadaErr.setLong(7, -1);

                pstmtInsRallamadaErr.setString(8, oRegistro.sDesDestino);

                if (oRegistro.iCodTipllamada == 8)
                    pstmtInsRallamadaErr.setString(8, oRegistro.sTipLlamada);

                pstmtInsRallamadaErr.setDouble(9, oRegistro.dPrecio);
                pstmtInsRallamadaErr.setDouble(10, oRegistro.dPrecio);
                pstmtInsRallamadaErr.setDouble(11, oRegistro.dPrecio);
                pstmtInsRallamadaErr.setLong(12, oRegistro.sDuracion2);
                pstmtInsRallamadaErr.setString(13, "35");
                pstmtInsRallamadaErr.setString(14, oRegistro.sId);
                pstmtInsRallamadaErr.setString(15, oRegistro.sPaisOrigen);
                if (oRegistro.sBandaCosteDestino != null && oRegistro.sBandaCosteDestino.length() > 1)
                    pstmtInsRallamadaErr.setString(16, oRegistro.sBandaCosteDestino); // Tarifa
                else
                    pstmtInsRallamadaErr.setString(16, "OMV"); // Tarifa
                pstmtInsRallamadaErr.setInt(17, oRegistro.iCodTipllamada); //
                pstmtInsRallamadaErr.setString(18, oRegistro.sTipLlamadaTraducido);
                pstmtInsRallamadaErr.setTimestamp(19, oRegistro.dChargestoptime);
                pstmtInsRallamadaErr.setString(20, oRegistro.B_OfferName_1);

                int i = pstmtInsRallamadaErr.executeUpdate();

                // pstAnomaIns.executeUpdate();

            } else {
                LlamarLLamadaYacum(oRegistro, pstmtInsRallamada, pstmtUps, pstmtAcu);
            }
        }
    }

    private int LlamarLLamadaYacum(cRegistro oRegistro, PreparedStatement pstmtInsRallamada, PreparedStatement pstmtUps, PreparedStatement pstmtAcu) {
        // TODO Auto-generated method stub
        try {
            System.out.println("Entras");
            if (oRegistro.sDestino == null || oRegistro.sDestino.equals(""))
                oRegistro.sDestino = " ";
            /*
             * 1 - Provincial 2 - Nacional 3 - Internacional 4 - Movil Nacional 5 - Local 7 - SMS 8 - Datos 9 - Roaming Voz 10 - Roaming Datos 11 -
             * Roaming Others 12 - Others
             * 
             */
            //
            // Insertar RA_LLAMADAS
            //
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

    private void procesaFicheroR(String sFichero, PreparedStatement pstGetLlamadas, PreparedStatement pstLlamadasUpdate,
            PreparedStatement pstAcumladosUpateTarif, PreparedStatement pstAnomaDEL, PreparedStatement pstmtInsRallamadaErr)
            throws IOException, SQLException, ParseException {
        // TODO Auto-generated method stub

        File oFichero = new File(sFichero);
        FileInputStream fis = new FileInputStream(oFichero);
        GZIPInputStream gzis = new GZIPInputStream(fis);
        InputStreamReader reader2 = new InputStreamReader(gzis);
        BufferedReader brStdIn = new BufferedReader(reader2);
        // ajara
        String s;
        while ((s = brStdIn.readLine()) != null) {
            cRegistro oRegistro = new cRegistro();
            String[] oZalma = s.split(",");

            oRegistro.sId = oZalma[9];
            oRegistro.sDuracion = "000000";
            oRegistro.sDuracion2 = new Long(oZalma[6]);
            oRegistro.sTipLlamadaTraducido = oZalma[0];

            if (oRegistro.sTipLlamadaTraducido.equals("Datos nacional"))
                oRegistro.iCodTipllamada = 8;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada nacional"))
                oRegistro.iCodTipllamada = 4;
            else if (oRegistro.sTipLlamadaTraducido.equals("SMS nacional") || oRegistro.sTipLlamadaTraducido.equals("SMS internacional")
                    || oRegistro.sTipLlamadaTraducido.equals("SMS premium") || oRegistro.sTipLlamadaTraducido.equals("SMS roaming"))
                oRegistro.iCodTipllamada = 7;
            else if (oRegistro.sTipLlamadaTraducido.equals("Datos roaming"))
                oRegistro.iCodTipllamada = 10;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada recibida roaming")
                    || oRegistro.sTipLlamadaTraducido.equals("Llamada emitida roaming"))
                oRegistro.iCodTipllamada = 9;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada internacional"))
                oRegistro.iCodTipllamada = 3;
            else
                oRegistro.iCodTipllamada = 11;

            oRegistro.sOrigen = oZalma[1];
            oRegistro.sDestino = oZalma[2];
            DateFormat dtF = new SimpleDateFormat("yyyyMMddhhmmss");
            oRegistro.sFecha = new Timestamp(dtF.parse(oZalma[10]).getTime());

            oRegistro.sDesDestino = oZalma[4];
            oRegistro.sPaisOrigen = oZalma[3];

            oRegistro.sBandaCosteDestino = oZalma[5];

            oRegistro.dPrecio = new Double(oZalma[7]).doubleValue();
            oRegistro.dChargestoptime = new Timestamp(dtF.parse(oZalma[11]).getTime());

            oRegistro.B_OfferName_1 = oZalma[8];

            pstGetLlamadas.setString(1, oRegistro.sId);
            ResultSet rsLL = pstGetLlamadas.executeQuery();

            boolean bEncontrado = false;
            if (rsLL.next()) {
                double oD = oRegistro.dPrecio - rsLL.getDouble("IMP_VENTA");

                pstLlamadasUpdate.setDouble(1, oRegistro.dPrecio);
                pstLlamadasUpdate.setDouble(2, oRegistro.dPrecio);
                pstLlamadasUpdate.setDouble(3, oRegistro.dPrecio);

                pstLlamadasUpdate.setString(4, oRegistro.sDesDestino);

                pstLlamadasUpdate.setString(5, oRegistro.sId);
                pstLlamadasUpdate.executeUpdate();
                /*
                 * pstAcumladosUpateTarif.setDouble(1, oD); pstAcumladosUpateTarif.setLong(2, rsLL.getLong("COD_ABONADO"));
                 * pstAcumladosUpateTarif.setLong(3, rsLL.getLong("COD_PERIODO")); pstAcumladosUpateTarif.setLong(4, rsLL.getLong("COD_CLIENTE"));
                 * pstAcumladosUpateTarif.executeUpdate();
                 */
                ////////// 777
                pstAcumladosUpateTarif.setDouble(1, oD);

                pstAcumladosUpateTarif.setLong(6, rsLL.getLong("COD_ABONADO"));
                pstAcumladosUpateTarif.setString(7, rsLL.getString("COD_PERIODO"));
                pstAcumladosUpateTarif.setInt(8, rsLL.getInt("COD_TIPLLAMADA"));

                pstAcumladosUpateTarif.setLong(9, rsLL.getLong("COD_CLIENTE"));

                if (rsLL.getInt("COD_TIPLLAMADA") == 8 || rsLL.getInt("COD_TIPLLAMADA") == 10) {
                    pstAcumladosUpateTarif.setLong(2, rsLL.getLong("DUR_LLAMADA2")); // DUR_LLAMADA
                    pstAcumladosUpateTarif.setLong(3, 0);
                    pstAcumladosUpateTarif.setLong(4, 1); // NUM_CONEXIONES
                    pstAcumladosUpateTarif.setLong(5, 0);

                } else if (rsLL.getInt("COD_TIPLLAMADA") == 7) {

                    pstAcumladosUpateTarif.setLong(2, 1); // DUR_LLAMADA
                    pstAcumladosUpateTarif.setLong(3, 1);
                    pstAcumladosUpateTarif.setLong(4, 0); // NUM_CONEXIONES
                    pstAcumladosUpateTarif.setLong(5, 1);

                } else // Voz o resto
                {

                    pstAcumladosUpateTarif.setLong(2, rsLL.getInt("DUR_LLAMADA2")); // DUR_LLAMADA
                    pstAcumladosUpateTarif.setLong(3, 1);
                    pstAcumladosUpateTarif.setLong(4, 0); // NUM_CONEXIONES
                    pstAcumladosUpateTarif.setLong(5, 0);
                }

                // SMS

                int kk = pstAcumladosUpateTarif.executeUpdate();
                /////////////

                bEncontrado = true;

            }
            rsLL.close();
            if (!bEncontrado) {
                pstAnomaDEL.setString(1, oRegistro.sId);
                pstAnomaDEL.executeUpdate();

                pstmtInsRallamadaErr.setString(1, oRegistro.sOrigen);
                pstmtInsRallamadaErr.setString(2, oRegistro.sDestino);
                pstmtInsRallamadaErr.setTimestamp(3, oRegistro.sFecha);

                pstmtInsRallamadaErr.setString(4, oRegistro.sDuracion);
                pstmtInsRallamadaErr.setString(5, "0");
                pstmtInsRallamadaErr.setLong(6, -1);
                pstmtInsRallamadaErr.setLong(7, -1);

                pstmtInsRallamadaErr.setString(8, oRegistro.sDesDestino);

                if (oRegistro.iCodTipllamada == 8)
                    pstmtInsRallamadaErr.setString(8, oRegistro.sTipLlamada);

                pstmtInsRallamadaErr.setDouble(9, oRegistro.dPrecio);
                pstmtInsRallamadaErr.setDouble(10, oRegistro.dPrecio);
                pstmtInsRallamadaErr.setDouble(11, oRegistro.dPrecio);
                pstmtInsRallamadaErr.setLong(12, oRegistro.sDuracion2);
                pstmtInsRallamadaErr.setString(13, "35");
                pstmtInsRallamadaErr.setString(14, oRegistro.sId);
                pstmtInsRallamadaErr.setString(15, oRegistro.sPaisOrigen);
                if (oRegistro.sBandaCosteDestino != null && oRegistro.sBandaCosteDestino.length() > 1)
                    pstmtInsRallamadaErr.setString(16, oRegistro.sBandaCosteDestino); // Tarifa
                else
                    pstmtInsRallamadaErr.setString(16, "OMV"); // Tarifa
                pstmtInsRallamadaErr.setInt(17, oRegistro.iCodTipllamada); //
                pstmtInsRallamadaErr.setString(18, oRegistro.sTipLlamadaTraducido);
                pstmtInsRallamadaErr.setTimestamp(19, oRegistro.dChargestoptime);
                pstmtInsRallamadaErr.setString(20, oRegistro.B_OfferName_1);

                int i = pstmtInsRallamadaErr.executeUpdate();
            }

        }
    }

    private void procesaFicheroD(String sFichero, PreparedStatement pstGetLlamadas, PreparedStatement pstLlamadasDelete,
            PreparedStatement pstAcumladosUpateTarif, PreparedStatement pstAnomaDEL, PreparedStatement pstComproba)
            throws IOException, SQLException, ParseException {
        // TODO Auto-generated method stub

        File oFichero = new File(sFichero);
        FileInputStream fis = new FileInputStream(oFichero);
        GZIPInputStream gzis = new GZIPInputStream(fis);
        InputStreamReader reader2 = new InputStreamReader(gzis);
        BufferedReader brStdIn = new BufferedReader(reader2);
        // ajara
        String s;
        while ((s = brStdIn.readLine()) != null) {
            cRegistro oRegistro = new cRegistro();
            String[] oZalma = s.split(",");

            oRegistro.sId = oZalma[9];
            oRegistro.sDuracion = "000000";
            oRegistro.sDuracion2 = new Long(oZalma[6]);
            oRegistro.sTipLlamadaTraducido = oZalma[0];

            if (oRegistro.sTipLlamadaTraducido.equals("Datos nacional"))
                oRegistro.iCodTipllamada = 8;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada nacional"))
                oRegistro.iCodTipllamada = 4;
            else if (oRegistro.sTipLlamadaTraducido.equals("SMS nacional") || oRegistro.sTipLlamadaTraducido.equals("SMS internacional")
                    || oRegistro.sTipLlamadaTraducido.equals("SMS premium") || oRegistro.sTipLlamadaTraducido.equals("SMS roaming"))
                oRegistro.iCodTipllamada = 7;
            else if (oRegistro.sTipLlamadaTraducido.equals("Datos roaming"))
                oRegistro.iCodTipllamada = 10;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada recibida roaming")
                    || oRegistro.sTipLlamadaTraducido.equals("Llamada emitida roaming"))
                oRegistro.iCodTipllamada = 9;
            else if (oRegistro.sTipLlamadaTraducido.equals("Llamada internacional"))
                oRegistro.iCodTipllamada = 3;
            else
                oRegistro.iCodTipllamada = 11;

            oRegistro.sOrigen = oZalma[1];
            oRegistro.sDestino = oZalma[2];
            DateFormat dtF = new SimpleDateFormat("yyyyMMddhhmmss");
            oRegistro.sFecha = new Timestamp(dtF.parse(oZalma[10]).getTime());

            oRegistro.sDesDestino = oZalma[4];
            oRegistro.sPaisOrigen = oZalma[3];

            oRegistro.sBandaCosteDestino = oZalma[5];

            oRegistro.dPrecio = new Double(oZalma[7]).doubleValue() * -1;
            oRegistro.dChargestoptime = new Timestamp(dtF.parse(oZalma[11]).getTime());

            oRegistro.B_OfferName_1 = oZalma[8];

            pstGetLlamadas.setString(1, oRegistro.sId);
            ResultSet rsLL = pstGetLlamadas.executeQuery();

            boolean bEncontrado = false;
            if (rsLL.next()) {

                pstComproba.setLong(1, oRegistro.lCodCliente);
                pstComproba.setString(2, oRegistro.sPeriodo);

                ResultSet rsBI = pstComproba.executeQuery();
                int iBEnc = 0;
                if (rsBI.next()) {
                    if (rsBI.getInt(1) > 0) {
                        iBEnc = 1;
                    }
                }
                rsBI.close();

                if (iBEnc == 0) {

                    pstAcumladosUpateTarif.setDouble(1, rsLL.getDouble("IMP_NETO"));

                    pstAcumladosUpateTarif.setLong(6, rsLL.getLong("COD_ABONADO"));
                    pstAcumladosUpateTarif.setString(7, rsLL.getString("COD_PERIODO"));
                    pstAcumladosUpateTarif.setInt(8, rsLL.getInt("COD_TIPLLAMADA"));

                    pstAcumladosUpateTarif.setLong(9, rsLL.getLong("COD_CLIENTE"));

                    if (rsLL.getInt("COD_TIPLLAMADA") == 8 || rsLL.getInt("COD_TIPLLAMADA") == 10) {
                        pstAcumladosUpateTarif.setLong(2, rsLL.getLong("DUR_LLAMADA2")); // DUR_LLAMADA
                        pstAcumladosUpateTarif.setLong(3, 0);
                        pstAcumladosUpateTarif.setLong(4, 1); // NUM_CONEXIONES
                        pstAcumladosUpateTarif.setLong(5, 0);

                    } else if (rsLL.getInt("COD_TIPLLAMADA") == 7) {

                        pstAcumladosUpateTarif.setLong(2, 1); // DUR_LLAMADA
                        pstAcumladosUpateTarif.setLong(3, 1);
                        pstAcumladosUpateTarif.setLong(4, 0); // NUM_CONEXIONES
                        pstAcumladosUpateTarif.setLong(5, 1);

                    } else // Voz o resto
                    {
                        pstAcumladosUpateTarif.setLong(2, rsLL.getInt("DUR_LLAMADA2")); // DUR_LLAMADA
                        pstAcumladosUpateTarif.setLong(3, 1);
                        pstAcumladosUpateTarif.setLong(4, 0); // NUM_CONEXIONES
                        pstAcumladosUpateTarif.setLong(5, 0);
                    }

                    // SMS

                    int kk = pstAcumladosUpateTarif.executeUpdate();

                    System.out.println(kk);
                    if (kk > 0) {
                        pstLlamadasDelete.setString(1, oRegistro.sId);
                        pstLlamadasDelete.executeUpdate();

                    }
                    bEncontrado = true;
                }
            }
            rsLL.close();
            if (!bEncontrado) {
                pstAnomaDEL.setString(1, oRegistro.sId);
                pstAnomaDEL.executeUpdate();
            }
        }
    }

    public static void main(String args[]) throws Exception {

        System.out.println("PArametros URL-JDBC COD_CONEXION  Cod_pEPRIODO");
        System.out.println("URL-JDBC URL COMPLETA");
        System.out.println("COD_CONEXION COdigo que referencia en GS_PARAM ej FTP_XTRA_U1 conexion 1..n ");
        FtpCdrsAvatelOMV oFtpCdrs = new FtpCdrsAvatelOMV();
        try {
            oFtpCdrs.getListing(args[0], args[2], args[1]);
        } catch (ArrayIndexOutOfBoundsException a) {
            oFtpCdrs.getListing(args[0], null, args[1]);
        }

    }
}
