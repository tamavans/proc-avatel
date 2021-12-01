package es.gossan.proc.avatel;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TreeMap;

import es.gossan.proc.utils.CSVWriter;

public class OmvExport {

    public static void main(String args[]) throws Exception {

        OmvExport oFtpCdrs = new OmvExport();
        try {
            oFtpCdrs.main2(args);
        } catch (ArrayIndexOutOfBoundsException a) {

        }
    }

    public void main2(String[] args) {

        File fF = new File("/tmp/OMVexport");
        if (fF.exists()) {
            System.out.println("Salida por fichero");
            return;
        }
        try {
            fF.createNewFile();
        } catch (IOException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        try {
            // Thread.sleep(10000);

            Connection connO;

            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());

            // System.setProperty("oracle.net.tns_admin", "/home/gossan/resources/config");

            // connO = DriverManager.getConnection("jdbc:oracle:thin:omv_app/OMV_APP@OMV");
            connO = DriverManager.getConnection("jdbc:oracle:thin:omv_own/OMV_OWN@OMV?TNS_ADMIN=/home/gossan/resources/config");
            connO.setAutoCommit(true);

            DateFormat dfAvatel = new SimpleDateFormat("yyyyMMddHHmmss");
            DateFormat dfION_reg = new SimpleDateFormat("dd/MM/yy HH:mm:ss");

            DateFormat dfION = new SimpleDateFormat("yyyyMMdd");
            DateFormat dfCABLEMOVIL = new SimpleDateFormat("dd-MM-yyyy");
            DateFormat dfCABLEMOVILhora = new SimpleDateFormat("HH:mm:ss");

            Date hoy = new Date();

            PreparedStatement pst = connO.prepareStatement("select B_UNIQUERECORDIDENTIFIER,IND_OPERACION,rowid from  ra_llamada_export  ");
            PreparedStatement pstDel = connO.prepareStatement("delete ra_llamada_export where rowid=? ");
            PreparedStatement pstLlam = connO.prepareStatement("select rowid,COD_CLIENTE,FEC_INILLAMADA,"
                    + "NUM_LLAMANTE,NUM_LLAMADO,DUR_LLAMADA2,IMP_NETO,TXT_TIPOLLAMADA,TXT_PAISORIGEN,DES_DESTINO,COD_TARIFA, "
                    + "COD_TIPLLAMADA, fec_finllamada,TXT_DESCUENTOOMV, cod_periodo, cod_abonado from ra_llamada where B_UNIQUERECORDIDENTIFIER=?");

            PreparedStatement pstUpLlam = connO.prepareStatement("update ra_llamada set fec_export=sysdate where rowid=?");
            PreparedStatement pstUpLlamRetasa = connO.prepareStatement("update ra_llamada set  fec_export_retasa=sysdate where rowid=?");

            PreparedStatement pstCliPadres = connO.prepareStatement(
                    "select * from cc_clientes a where a.cod_cliente=? and cod_sec = (select max(cod_sec) from cc_clientes b where b.cod_cliente=a.cod_cliente) ");

            PreparedStatement pstCliPadresFull = connO.prepareStatement(
                    "select * from cc_clientes a where a.cod_cliente is null and cod_sec = (select max(cod_sec) from cc_clientes b where b.cod_cliente=a.cod_cliente) ");

            PreparedStatement pstCliAtr = connO
                    .prepareStatement("select txt_valor from cc_cliente_atributo where cod_atributo=10001 and cod_cliente=?");

            PreparedStatement pstLlamadasDelete = connO.prepareStatement("delete ra_llamada where  B_UNIQUERECORDIDENTIFIER=?");

            PreparedStatement pstAcumladosUpateTarif = connO.prepareStatement(
                    "UPDATE RA_ACUMULADO SET  IMP_LLAMADA = IMP_LLAMADA - ?,DUR_LLAMADA2 = DUR_LLAMADA2 - ?, NUM_LLAMADAS = NUM_LLAMADAS - ?, NUM_CONEXIONES = NUM_CONEXIONES - ?, NUM_SEGUNDOS=NUM_SEGUNDOS-?   WHERE COD_ABONADO = ? AND COD_PERIODO = ? AND COD_OPERADOR = 22 AND COD_TIPLLAMADA = ? "
                            + " AND COD_FRANCONS = 1 AND COD_FRANHORASOC = 3 " + " AND TIP_MINUTO = 'N' AND NUM_FACTINTERNO = 0 AND COD_CLIENTE=?");

            TreeMap<Long, Long> oMCliP = new TreeMap<Long, Long>();
            TreeMap<Long, String> oMCliAtrib = new TreeMap<Long, String>();

            ResultSet rsG = pstCliPadresFull.executeQuery();
            String sRuta = "/DATA/gossan/RA/";
            while (rsG.next()) {

                long lCodCliente = rsG.getLong("cod_cliente");

                File fDir = new File(sRuta + lCodCliente);
                if (!fDir.exists())
                    fDir.mkdir();

                pstCliAtr.setLong(1, lCodCliente);
                ResultSet rsAt = pstCliAtr.executeQuery();
                String sAtrib = null;
                while (rsAt.next()) {
                    sAtrib = rsAt.getString("TXT_VALOR");
                }
                rsAt.close();
                if (sAtrib == null)
                    sAtrib = "OMV";
                oMCliAtrib.put(lCodCliente, sAtrib);

            }
            rsG.close();

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                String sId = rs.getString("B_UNIQUERECORDIDENTIFIER");
                pstLlam.setString(1, sId);

                int iOp = rs.getInt("IND_OPERACION");

                ResultSet rsL = pstLlam.executeQuery();
                while (rsL.next()) {

                    Long lCodCliente = rsL.getLong("COD_CLIENTE");
                    Long lCodClienteP = oMCliP.get(lCodCliente);

                    if (lCodClienteP == null) // No sabemos el cliente padre... me voy a buscarlo y cacheo
                    {
                        pstCliPadres.setLong(1, lCodCliente);
                        ResultSet rsCli = pstCliPadres.executeQuery();
                        while (rsCli.next()) {
                            lCodClienteP = rsCli.getLong("COD_CLIENTE_P");
                            oMCliP.put(lCodCliente, lCodClienteP);
                        }
                        rsCli.close();
                    }

                    if (lCodClienteP == null) {
                        // Error como queremos avisar
                    }

                    FileWriter fileWriter = null;
                    String sFormato = oMCliAtrib.get(lCodClienteP);
                    int iCodTipllamada = rsL.getInt("COD_TIPLLAMADA");
                    if (sFormato == null || sFormato.equals("OMV")) {
                        if (iOp == 1) {
                            fileWriter = new FileWriter("/DATA/gossan/RA/T" + lCodClienteP, true); // Set true for append mode
                        } else if (iOp == 3) {
                            fileWriter = new FileWriter("/DATA/gossan/RA/D" + lCodClienteP, true); // Set true for append mode
                        } else
                            fileWriter = new FileWriter("/DATA/gossan/RA/R" + lCodClienteP, true); // Set true for append mode

                        // escribir fichero
                        CSVWriter oCsv = new CSVWriter(fileWriter, ',', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_QUOTE_CHARACTER,
                                CSVWriter.DEFAULT_LINE_END);
                        String[] oSalida = new String[13];

                        Date oFecha = rsL.getTimestamp("FEC_INILLAMADA");
                        Date oFechaFin = rsL.getTimestamp("FEC_FINLLAMADA");
                        oSalida[1] = rsL.getString("NUM_LLAMANTE");
                        oSalida[2] = rsL.getString("NUM_LLAMADO").trim();

                        oSalida[6] = rsL.getString("DUR_LLAMADA2");
                        oSalida[7] = rsL.getString("IMP_NETO");
                        oSalida[8] = rsL.getString("TXT_DESCUENTOOMV");

                        oSalida[0] = rsL.getString("TXT_TIPOLLAMADA");
                        oSalida[3] = rsL.getString("TXT_PAISORIGEN");
                        oSalida[4] = rsL.getString("DES_DESTINO");
                        if (!rsL.getString("COD_TARIFA").equals("OMV"))
                            oSalida[5] = rsL.getString("COD_TARIFA");
                        else
                            oSalida[5] = "";

                        oSalida[9] = sId;
                        oSalida[10] = dfAvatel.format(oFecha);
                        if (oFechaFin != null)
                            oSalida[11] = dfAvatel.format(oFechaFin);
                        oSalida[12] = rsL.getString("COD_CLIENTE");

                        oCsv.writeNext(oSalida);
                        oCsv.flush();

                        fileWriter.close();
                    } else if (sFormato.equals("ION")) {
                        String sTipoLlamadaAvatel = rsL.getString("TXT_TIPOLLAMADA");

                        if (iCodTipllamada == 7) {
                            fileWriter = new FileWriter("/DATA/gossan/RA/" + dfION.format(hoy) + "-sms-salientes-" + lCodClienteP + ".csv", true);
                            String[] oSalida = new String[7];

                            Date oFecha = rsL.getDate("FEC_INILLAMADA");
                            CSVWriter oCsv = new CSVWriter(fileWriter, ';', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_QUOTE_CHARACTER,
                                    CSVWriter.DEFAULT_LINE_END);
                            oSalida[0] = "1";
                            oSalida[1] = dfION_reg.format(oFecha);
                            oSalida[2] = rsL.getString("NUM_LLAMANTE").trim();
                            oSalida[3] = rsL.getString("NUM_LLAMADO").trim();

                            oSalida[5] = "1";
                            oSalida[6] = rsL.getString("IMP_NETO");
                            oSalida[4] = rsL.getString("TXT_TIPOLLAMADA");

                            // oSalida[7] = sId;

                            oCsv.writeNext(oSalida);
                            oCsv.flush();

                            fileWriter.close();
                        } else if (iCodTipllamada == 8 || iCodTipllamada == 10) {
                            fileWriter = new FileWriter("/DATA/gossan/RA/" + dfION.format(hoy) + "-datos-salientes-" + lCodClienteP + ".csv", true);
                            String[] oSalida = new String[5];

                            Date oFecha = rsL.getDate("FEC_INILLAMADA");
                            CSVWriter oCsv = new CSVWriter(fileWriter, ';', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_QUOTE_CHARACTER,
                                    CSVWriter.DEFAULT_LINE_END);

                            oSalida[0] = dfION_reg.format(oFecha);
                            oSalida[1] = rsL.getString("NUM_LLAMANTE").trim();
                            // oSalida[3] = rsL.getString("NUM_LLAMADO").trim();

                            oSalida[2] = "" + (rsL.getLong("DUR_LLAMADA2") * 1024);
                            oSalida[3] = rsL.getString("IMP_NETO");
                            // oSalida[4] = sTipoLlamadaAvatel;
                            oSalida[4] = "Gprs_Mo_Nac";
                            if (iCodTipllamada == 10)
                                oSalida[4] = "Gprs_Mo_Roaming_IP_" + rsL.getString("COD_TARIFA").replace(" ", "");

                            oCsv.writeNext(oSalida);
                            oCsv.flush();

                            fileWriter.close();
                        } else if (sTipoLlamadaAvatel.equals("Llamada recibida roaming")) {
                            fileWriter = new FileWriter("/DATA/gossan/RA/" + dfION.format(hoy) + "-voz-entrantes-" + lCodClienteP + ".csv", true);
                            String[] oSalida = new String[9];

                            Date oFecha = rsL.getDate("FEC_INILLAMADA");
                            CSVWriter oCsv = new CSVWriter(fileWriter, ';', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_QUOTE_CHARACTER,
                                    CSVWriter.DEFAULT_LINE_END);
                            oSalida[0] = "1";
                            oSalida[1] = dfION_reg.format(oFecha);
                            oSalida[2] = rsL.getString("NUM_LLAMANTE").trim();
                            oSalida[3] = rsL.getString("NUM_LLAMADO").trim();
                            oSalida[4] = rsL.getString("TXT_TIPOLLAMADA") + " " + rsL.getString("COD_TARIFA");

                            oSalida[5] = "" + (rsL.getLong("DUR_LLAMADA2"));
                            oSalida[6] = rsL.getString("IMP_NETO");
                            oSalida[7] = "M";

                            oSalida[8] = sId;

                            oCsv.writeNext(oSalida);
                            oCsv.flush();

                            fileWriter.close();
                        } else {
                            fileWriter = new FileWriter(
                                    sRuta + "/" + lCodClienteP + "/" + dfION.format(hoy) + "-voz-salientes-" + lCodClienteP + ".csv", true);
                            String[] oSalida = new String[8];

                            Date oFecha = rsL.getDate("FEC_INILLAMADA");
                            CSVWriter oCsv = new CSVWriter(fileWriter, ';', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_QUOTE_CHARACTER,
                                    CSVWriter.DEFAULT_LINE_END);
                            oSalida[0] = "1";
                            oSalida[1] = dfION_reg.format(oFecha);
                            oSalida[2] = rsL.getString("NUM_LLAMANTE").trim();
                            oSalida[3] = rsL.getString("NUM_LLAMADO").trim();
                            oSalida[4] = rsL.getString("TXT_TIPOLLAMADA");

                            oSalida[5] = "" + (rsL.getLong("DUR_LLAMADA2"));
                            oSalida[6] = rsL.getString("IMP_NETO");
                            oSalida[7] = "M";

                            // oSalida[8] = sId;

                            oCsv.writeNext(oSalida);
                            oCsv.flush();

                            fileWriter.close();
                        }

                    } else if (sFormato.equals("CABLEMOVIL")) {
                        fileWriter = new FileWriter(sRuta + "/" + lCodClienteP + "/mvno_" + lCodClienteP + "-" + dfION.format(hoy) + ".txt", true);
                        String[] oSalida = new String[13];

                        Date oFecha = rsL.getDate("FEC_INILLAMADA");
                        CSVWriter oCsv = new CSVWriter(fileWriter, ';', CSVWriter.NO_QUOTE_CHARACTER, CSVWriter.NO_QUOTE_CHARACTER,
                                CSVWriter.DEFAULT_LINE_END);
                        if (iCodTipllamada == 7) {
                            oSalida[0] = "SMS";
                            oSalida[7] = "0";
                            oSalida[8] = "0";
                            oSalida[9] = "0";
                        } else if (iCodTipllamada == 8 || iCodTipllamada == 10) {
                            oSalida[0] = "DAT";
                            oSalida[7] = "0";
                            oSalida[8] = "" + (rsL.getLong("DUR_LLAMADA2") * 1024);
                            oSalida[9] = "0";
                        } else {
                            oSalida[0] = "VOZ";
                            oSalida[7] = "" + (rsL.getLong("DUR_LLAMADA2"));
                            oSalida[8] = "0";
                            oSalida[9] = "0";
                        }

                        oSalida[1] = lCodCliente.toString();
                        oSalida[2] = rsL.getString("NUM_LLAMANTE").trim();
                        oSalida[4] = rsL.getString("COD_TARIFA");
                        oSalida[3] = rsL.getString("NUM_LLAMADO").trim();
                        oSalida[5] = dfCABLEMOVIL.format(oFecha);
                        oSalida[6] = dfCABLEMOVILhora.format(oFecha);

                        oSalida[10] = rsL.getString("TXT_TIPOLLAMADA");

                        oSalida[11] = rsL.getString("IMP_NETO");

                        oCsv.writeNext(oSalida);
                        oCsv.flush();

                        fileWriter.close();
                    }
                    if (iOp == 1) {
                        pstUpLlam.setString(1, rsL.getString("rowid"));
                        pstUpLlam.executeUpdate();
                    } else if (iOp == 3) {

                        pstAcumladosUpateTarif.setDouble(1, rsL.getDouble("IMP_NETO"));

                        pstAcumladosUpateTarif.setLong(6, rsL.getLong("COD_ABONADO"));
                        pstAcumladosUpateTarif.setString(7, rsL.getString("COD_PERIODO"));
                        pstAcumladosUpateTarif.setInt(8, rsL.getInt("COD_TIPLLAMADA"));

                        pstAcumladosUpateTarif.setLong(9, rsL.getLong("COD_CLIENTE"));

                        if (rsL.getInt("COD_TIPLLAMADA") == 8 || rsL.getInt("COD_TIPLLAMADA") == 10) {
                            pstAcumladosUpateTarif.setLong(2, rsL.getLong("DUR_LLAMADA2")); // DUR_LLAMADA
                            pstAcumladosUpateTarif.setLong(3, 0);
                            pstAcumladosUpateTarif.setLong(4, 1); // NUM_CONEXIONES
                            pstAcumladosUpateTarif.setLong(5, 0);

                        } else if (rsL.getInt("COD_TIPLLAMADA") == 7) {

                            pstAcumladosUpateTarif.setLong(2, 1); // DUR_LLAMADA
                            pstAcumladosUpateTarif.setLong(3, 1);
                            pstAcumladosUpateTarif.setLong(4, 0); // NUM_CONEXIONES
                            pstAcumladosUpateTarif.setLong(5, 1);

                        } else // Voz o resto
                        {

                            pstAcumladosUpateTarif.setLong(2, 0); // DUR_LLAMADA
                            pstAcumladosUpateTarif.setLong(3, 1);
                            pstAcumladosUpateTarif.setLong(4, 0); // NUM_CONEXIONES
                            pstAcumladosUpateTarif.setLong(5, rsL.getInt("DUR_LLAMADA2"));
                        }

                        // SMS

                        int kk = pstAcumladosUpateTarif.executeUpdate();

                        System.out.println(kk);

                        pstLlamadasDelete.setString(1, sId);
                        pstLlamadasDelete.executeUpdate();

                    } else {
                        pstUpLlamRetasa.setString(1, rsL.getString("rowid"));
                        pstUpLlamRetasa.executeUpdate();
                    }

                    // si es procesado lo borro
                    pstDel.setString(1, rs.getString("rowid"));
                    pstDel.executeUpdate();

                }
                rsL.close();

            }
            rs.close();

        } catch (SQLException | IOException sq) {
            sq.printStackTrace();
        }
        fF.delete();
    }

}
