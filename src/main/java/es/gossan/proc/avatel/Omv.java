package es.gossan.proc.avatel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.TreeSet;

public class Omv {

    PreparedStatement pstPeriCli;

    PreparedStatement pstPeri;

    PreparedStatement pstmtAbo;

    PreparedStatement pstmtInsRallamada;

    PreparedStatement pstmtUps;

    PreparedStatement pstmtAcu;

    PreparedStatement pstmtIns;
    PreparedStatement pstGetLlamadas;
    PreparedStatement pstLlamadasUpdate;

    PreparedStatement pstAcumladosUpateTarif;
    PreparedStatement pstGetLlamadasExport;

    PreparedStatement pstComproba;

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

    public static void main(String args[]) throws Exception {

        Omv oFtpCdrs = new Omv();
        try {
            oFtpCdrs.main2(args);
        } catch (ArrayIndexOutOfBoundsException a) {

        }
    }

    public void main2(String[] args) {
        // String sUser = args[0];
        // String sPasswd = args[1];
        // String sDataBase = args[2];

        try {

            Connection connP, connO;
            Class.forName("org.postgresql.Driver");

            connP = DriverManager.getConnection("jdbc:postgresql://10.45.101.156:5432/cdr_pro", "cdr_pro", "CDR_PRO");
            connP.setAutoCommit(true);
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());

            // System.setProperty("oracle.net.tns_admin", "/home/gossan/resources/config");

            // connO = DriverManager.getConnection("jdbc:oracle:thin:omv_app/OMV_APP@OMV");
            connO = DriverManager.getConnection("jdbc:oracle:thin:omv_own/OMV_OWN@OMV?TNS_ADMIN=/home/gossan/resources/config");
            connO.setAutoCommit(true);
            PreparedStatement pst = connP.prepareStatement("Select * from cdr_own_pro.cdr_gossan");
            PreparedStatement pstOCS = connP
                    .prepareStatement("Select * from cdr_own_pro.cdr_tb_mediacion_ocs where b_uniquerecordidentifier = ? and  b_fechainicio = ? ");

            PreparedStatement pstDEL = connP
                    .prepareStatement("delete from cdr_own_pro.cdr_gossan where b_uniquerecordidentifier = ? and  b_fechainicio = ?");
            PreparedStatement pstOCSUP_1 = connP.prepareStatement(
                    "update cdr_own_pro.cdr_tb_mediacion_ocs set statusid = 1, fecha_procesado_omv = now() where b_uniquerecordidentifier = ? and  b_fechainicio = ?");
            PreparedStatement pstOCSUP_2 = connP.prepareStatement(
                    "update cdr_own_pro.cdr_tb_mediacion_ocs set statusid = 3, fecha_retarificacion_omv = now() where b_uniquerecordidentifier = ? and  b_fechainicio = ?");
            PreparedStatement pstOCSUP_3 = connP.prepareStatement(
                    "update cdr_own_pro.cdr_tb_mediacion_ocs set statusid = 5, fecha_destarificacion_omv = now() where b_uniquerecordidentifier = ? and  b_fechainicio = ?");

            //// ORACLE

            String sFranHoraDefault = "3";

            pstmtAbo = connO.prepareStatement(
                    "SELECT * FROM BI_ABONADOS WHERE TXT_TERMINAL =? and fec_desde <= ? and (fec_HASTA >= ? or fec_HASTA is null ) ");

            pstmtInsRallamada = connO.prepareStatement(
                    "INSERT INTO RA_LLAMADA ( NUM_LLAMANTE, NUM_LLAMADO, FEC_INILLAMADA, DUR_LLAMADA, COD_PERIODO, COD_PROVINCIAORI, COD_DISTRITORI, COD_ABONADO, COD_CLIENTE, COD_PROVINCIADES, COD_DISTRITODES, DES_DESTINO, IMP_VENTA, IMP_COSTE, IMP_NETO, FEC_HASTALLAM, NUM_BLOQUE, COD_FRANJAHORARIA, COD_NRN,DUR_LLAMADA2,COD_CARRIER,b_uniquerecordidentifier,TXT_PAISORIGEN,COD_TARIFA,COD_TIPLLAMADA,TXT_TIPOLLAMADA,FEC_FINLLAMADA,TXT_DESCUENTOOMV) "// B_OfferName_1
                            + "VALUES ( ?,? ,? , ?, ?, NULL,NULL,?, ?, NULL   ,NULL ,? ,?,? ,? , SYSDATE," + "-1," + sFranHoraDefault
                            + ",NULL,? ,?,?,?,?,?, ?,?,?)");
            PreparedStatement pstmtInsRallamadaErr = connO.prepareStatement(
                    "INSERT INTO RA_LLAMADA_CONGELADAS ( NUM_LLAMANTE, NUM_LLAMADO, FEC_INILLAMADA, DUR_LLAMADA, COD_PERIODO, COD_PROVINCIAORI, COD_DISTRITORI, COD_ABONADO, COD_CLIENTE, COD_PROVINCIADES, COD_DISTRITODES, DES_DESTINO, IMP_VENTA, IMP_COSTE, IMP_NETO, FEC_HASTALLAM, NUM_BLOQUE, COD_FRANJAHORARIA, COD_NRN,DUR_LLAMADA2,COD_CARRIER,b_uniquerecordidentifier,TXT_PAISORIGEN,COD_TARIFA,COD_TIPLLAMADA,TXT_TIPOLLAMADA,FEC_FINLLAMADA,TXT_DESCUENTOOMV) "
                            + "VALUES ( ?,? ,? , ?, ?, NULL,NULL,?, ?, NULL   ,NULL ,? ,?,? ,? , SYSDATE," + "-1," + sFranHoraDefault
                            + ",NULL,? ,?,?,?,?,?, ?,?,?)");

            PreparedStatement pstmtUpdRallamadaErr = connO
                    .prepareStatement("UPDATE RA_LLAMADA_CONGELADAS set IMP_NETO =? where  b_uniquerecordidentifier=?");

            pstmtUps = connO.prepareStatement(
                    "UPDATE RA_ACUMULADO SET NUM_SEGUNDOS = NUM_SEGUNDOS + TO_CHAR(TO_DATE(?, 'HH24MISS'), 'SSSSS'), IMP_LLAMADA = IMP_LLAMADA + ?, DUR_LLAMADA2 = DUR_LLAMADA2 + ?, NUM_LLAMADAS = NUM_LLAMADAS + ?, NUM_CONEXIONES = NUM_CONEXIONES + ? WHERE COD_ABONADO = ? AND COD_PERIODO = ? AND COD_OPERADOR = ? AND COD_TIPLLAMADA = ?"
                            + " AND COD_FRANCONS = 1 AND COD_FRANHORASOC = " + sFranHoraDefault
                            + " AND TIP_MINUTO = 'N' AND NUM_FACTINTERNO = 0 AND COD_CLIENTE=?");

            pstmtAcu = connO.prepareStatement(
                    "INSERT INTO RA_ACUMULADO (COD_ABONADO, COD_PERIODO, COD_TIPLLAMADA, COD_FRANCONS, COD_FRANHORASOC,TIP_MINUTO, NUM_FACTINTERNO, COD_CLIENTE, NUM_LLAMADAS, NUM_SEGUNDOS, IMP_LLAMADA,DUR_LLAMADA2,NUM_CONEXIONES,COD_OPERADOR) VALUES (?,?,"
                            + "?,1," + sFranHoraDefault + ",'N',0,?,?,TO_CHAR(TO_DATE(?,'HH24MISS'),'SSSSS'),?,?,?,?)");

            PreparedStatement pstPeriCli = connO.prepareStatement(
                    "SELECT COD_PERIODO,to_char(fec_desde,'J') FROM BI_CLIENTES where cod_cliente=? and ind_facturado=0 order by fec_desde");

            PreparedStatement pstPeri = connO
                    .prepareStatement("SELECT COD_PERIODO,to_char(fec_desde,'J'),cod_ciclo,fec_desde_movil,fec_hasta_movil FROM BI_PERIODOS ");

            PreparedStatement pstAnomaDEL = connO.prepareStatement("delete RA_LLAMADA_CONGELADAS where B_UNIQUERECORDIDENTIFIER = ?");

            // PreparedStatement pstAnomaIns = connO.prepareStatement("");

            pstGetLlamadas = connO.prepareStatement("select * from ra_llamada where B_UNIQUERECORDIDENTIFIER=?");

            pstLlamadasUpdate = connO.prepareStatement(
                    "update ra_llamada set imp_neto=?,imp_venta=imp_neto,imp_coste=imp_neto, des_destino=? where  B_UNIQUERECORDIDENTIFIER=?");

            pstAcumladosUpateTarif = connO.prepareStatement(
                    "UPDATE RA_ACUMULADO SET  IMP_LLAMADA = IMP_LLAMADA + ?  WHERE COD_ABONADO = ? AND COD_PERIODO = ? AND COD_OPERADOR = 22 AND COD_TIPLLAMADA = ? "
                            + " AND COD_FRANCONS = 1 AND COD_FRANHORASOC = " + sFranHoraDefault
                            + " AND TIP_MINUTO = 'N' AND NUM_FACTINTERNO = 0 AND COD_CLIENTE=?");

            pstGetLlamadasExport = connO.prepareStatement("insert into ra_llamada_export  (B_UNIQUERECORDIDENTIFIER,IND_OPERACION) values (?,?)");

            pstComproba = connO.prepareStatement(
                    "select ind_facturado from bi_clientes where cod_cliente=(select cod_cliente_p from bi_clientes where cod_cliente=? and cod_periodo=?) and cod_periodo=? ");

            TreeSet<String> oL = new TreeSet<String>();

            ResultSet rsP = pstPeri.executeQuery();
            while (rsP.next()) {
                oL.add(rsP.getString(1) + ";" + rsP.getString(2) + ";" + rsP.getString(3) + ";" + rsP.getTimestamp(4).getTime() + ";"
                        + rsP.getTimestamp(5).getTime());
            }
            rsP.close();
            pstPeri.close();

            // System.out.println(oL.toString());

            // String[] array = new String[oL.size()];

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Timestamp oFecha = rs.getTimestamp("b_fechainicio");
                String sId = rs.getString("b_uniquerecordidentifier");
                pstOCS.setTimestamp(2, oFecha);
                pstOCS.setString(1, sId);

                ResultSet rsOCS = pstOCS.executeQuery();
                while (rsOCS.next()) {
                    /*
                     * 1 - Provincial 2 - Nacional 3 - Internacional 4 - Movil Nacional 5 - Local 7 - SMS 8 - Datos 9 - Roaming Voz 10 - Roaming Datos
                     * 11 - Roaming Others 12 - Others
                     * 
                     */

                    cRegistro oRegistro = new cRegistro();
                    oRegistro.sId = rsOCS.getString("b_uniquerecordidentifier");

                    if (rsOCS.getString("unidadesduracion").equals("B")) {
                        oRegistro.sDuracion = "000000";
                        oRegistro.sDuracion2 = rsOCS.getLong("b_duracion") / 1024;
                    } else {
                        oRegistro.sDuracion2 = rsOCS.getLong("b_duracion");
                        Date date = new Date(rsOCS.getLong("b_duracion") * 1000);

                        oRegistro.sDuracion = String.format("%02d%02d%02d", oRegistro.sDuracion2 / 3600, (oRegistro.sDuracion2 / 60) % 60,
                                oRegistro.sDuracion2 % 60);
                        // new SimpleDateFormat("HHmmss").format(date);

                    }
                    oRegistro.sTipLlamada = rsOCS.getString("b_tipollamada");

                    if (rsOCS.getString("b_tipollamada").equals("NationalVoice"))
                        oRegistro.sTipLlamadaTraducido = "Llamada nacional";
                    else if (rsOCS.getString("b_tipollamada").equals("NationalSMS"))
                        oRegistro.sTipLlamadaTraducido = "SMS nacional";
                    else if (rsOCS.getString("b_tipollamada").equals("NationalData"))
                        oRegistro.sTipLlamadaTraducido = "Datos nacional";
                    else if (rsOCS.getString("b_tipollamada").equals("InternationalVoice"))
                        oRegistro.sTipLlamadaTraducido = "Llamada internacional";
                    else if (rsOCS.getString("b_tipollamada").equals("InternationalSMS"))
                        oRegistro.sTipLlamadaTraducido = "SMS internacional";
                    else if (rsOCS.getString("b_tipollamada").equals("RoamingSMS"))
                        oRegistro.sTipLlamadaTraducido = "SMS roaming";
                    else if (rsOCS.getString("b_tipollamada").equals("RoamingVoiceMTC"))
                        oRegistro.sTipLlamadaTraducido = "Llamada recibida roaming";
                    else if (rsOCS.getString("b_tipollamada").equals("RoamingVoiceMOC"))
                        oRegistro.sTipLlamadaTraducido = "Llamada emitida roaming";
                    else if (rsOCS.getString("b_tipollamada").equals("RoamingData"))
                        oRegistro.sTipLlamadaTraducido = "Datos roaming";
                    else if (rsOCS.getString("b_tipollamada").equals("SMSPremium"))
                        oRegistro.sTipLlamadaTraducido = "SMS premium";
                    else
                        oRegistro.sTipLlamadaTraducido = rsOCS.getString("b_tipollamada");

                    if (rsOCS.getString("b_tipollamada").equals("NationalData"))
                        oRegistro.iCodTipllamada = 8;
                    else if (rsOCS.getString("b_tipollamada").equals("NationalVoice"))
                        oRegistro.iCodTipllamada = 4;
                    else if (rsOCS.getString("b_tipollamada").equals("NationalSMS") || rsOCS.getString("b_tipollamada").equals("InternationalSMS")
                            || rsOCS.getString("b_tipollamada").equals("SMSPremium") || rsOCS.getString("b_tipollamada").equals("RoamingSMS"))
                        oRegistro.iCodTipllamada = 7;
                    else if (rsOCS.getString("b_tipollamada").equals("RoamingData"))
                        oRegistro.iCodTipllamada = 10;
                    else if (rsOCS.getString("b_tipollamada").contains("RoamingVoice"))
                        oRegistro.iCodTipllamada = 9;
                    else if (rsOCS.getString("b_tipollamada").contains("Roaming"))
                        oRegistro.iCodTipllamada = 11;
                    else if (rsOCS.getString("b_tipollamada").equals("InternationalVoice"))
                        oRegistro.iCodTipllamada = 3;
                    else
                        oRegistro.iCodTipllamada = 12;

                    oRegistro.sOrigen = rsOCS.getString("b_numerollamante");
                    if (rsOCS.getString("b_tipollamada").equals("RoamingVoiceMTC"))
                        oRegistro.sDestino = rsOCS.getString("b_numerollamado");
                    else
                        oRegistro.sDestino = rsOCS.getString("b_numerollamado");
                    oRegistro.sFecha = rsOCS.getTimestamp("b_fechainicio");

                    oRegistro.sDesDestino = rsOCS.getString("b_paisdestino");
                    if (rsOCS.getString("b_tipollamada").equals("RoamingVoiceMTC"))
                        oRegistro.sPaisOrigen = null;
                    else
                        oRegistro.sPaisOrigen = rsOCS.getString("b_paisorigen");

                    // System.out.println("[" + rsOCS.getString("b_bandacostedestino") + "][" + rsOCS.getString("b_bandacostedestino").length() +
                    // "]");
                    if (rsOCS.getString("b_bandacostedestino") == null || rsOCS.getString("b_bandacostedestino").length() == 0)
                        oRegistro.sBandaCosteDestino = rsOCS.getString("b_bandacosteorigen");
                    else
                        oRegistro.sBandaCosteDestino = rsOCS.getString("b_bandacosteorigen") + " - " + rsOCS.getString("b_bandacostedestino");

                    // oRegistro.sBandaCosteDestino = rsOCS.getString("b_bandacostedestino");
                    oRegistro.dPrecio = rsOCS.getDouble("b_coste");
                    oRegistro.dChargestoptime = rsOCS.getTimestamp("B_chargestoptime");

                    oRegistro.B_OfferName_1 = rsOCS.getString("B_OfferName_1");

                    // System.out.println("["
                    pstmtAbo.setString(1, oRegistro.sOrigen);
                    pstmtAbo.setTimestamp(2, oRegistro.sFecha);
                    pstmtAbo.setTimestamp(3, oRegistro.sFecha);
                    ResultSet rsAbo = pstmtAbo.executeQuery();
                    int sw = 0;
                    while (rsAbo.next()) {

                        oRegistro.lCodAbonado = rsAbo.getLong("COD_ABONADO");
                        oRegistro.lCodCliente = rsAbo.getLong("COD_CLIENTE");

                        String sCodCiclo = rsAbo.getString("cod_ciclo");

                        long lFechaDesde = 0;
                        // System.out.println(oL.size());
                        Object[] arr = oL.toArray();
                        for (int j = 0; j < oL.size(); j++) {
                            String[] oR = ((String) arr[j]).split(";");
                            Long lFeDesde = new Long(oR[3]);
                            Long lFeHasta = new Long(oR[4]);

                            if (oR[2].equals(sCodCiclo) && lFeDesde <= oRegistro.sFecha.getTime() && lFeHasta >= oRegistro.sFecha.getTime()) {
                                oRegistro.sPeriodo = oR[0];
                                lFechaDesde = new Long(oR[1]);
                                break;
                            }
                        }

                        // System.out.println(oRegistro.sPeriodo);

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

                    // System.out.println(oRegistro.sDuracion + " " + oRegistro.lCodAbonado + " " + oRegistro.sOrigen + " " + oRegistro.sFecha);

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
                        pstmtInsRallamadaErr.setString(13, "22");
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

                        pstDEL.setTimestamp(2, oFecha);
                        pstDEL.setString(1, sId);
                        pstDEL.executeUpdate();

                        pstOCSUP_1.setTimestamp(2, oFecha);
                        pstOCSUP_1.setString(1, sId);
                        pstOCSUP_1.executeUpdate();

                        // pstAnomaIns.executeUpdate();

                    } else if (rsOCS.getInt("statusid") == 4) {
                        System.out.println("Status a 2");
                        // Id tipo operatica
                        // Si es modificacion
                        // Buscar ra_llamada, updatear (enviado a no) y buscar acumulado y updatear
                        int sw1 = deleteLlamadas(oRegistro);

                        System.out.println(sw1);
                        if (sw1 == 1) {
                            pstDEL.setTimestamp(2, oFecha);
                            pstDEL.setString(1, sId);
                            pstDEL.executeUpdate();

                            pstOCSUP_3.setTimestamp(2, oFecha);
                            pstOCSUP_3.setString(1, sId);
                            pstOCSUP_3.executeUpdate();
                        }

                    } else if (rsOCS.getInt("statusid") == 2) {
                        System.out.println("Status a 2");
                        // Id tipo operatica
                        // Si es modificacion
                        // Buscar ra_llamada, updatear (enviado a no) y buscar acumulado y updatear
                        int sw1 = UpdateLlamadas(oRegistro, oRegistro.lCodCliente);

                        if (sw1 == 1) {
                            pstDEL.setTimestamp(2, oFecha);
                            pstDEL.setString(1, sId);
                            pstDEL.executeUpdate();

                            pstOCSUP_2.setTimestamp(2, oFecha);
                            pstOCSUP_2.setString(1, sId);
                            pstOCSUP_2.executeUpdate();
                        }

                    } else if (rsOCS.getInt("statusid") == 0) {
                        // System.out.println("Status a 0");

                        int sw1 = LlamarLLamadaYacum(oRegistro);

                        if (sw1 == 1) {

                            // Updatear statusid +1
                            // Borrar cdr_gossan
                            pstDEL.setTimestamp(2, oFecha);
                            pstDEL.setString(1, sId);
                            pstDEL.executeUpdate();

                            pstOCSUP_1.setTimestamp(2, oFecha);
                            pstOCSUP_1.setString(1, sId);
                            pstOCSUP_1.executeUpdate();
                        } else if (sw1 == 3) {
                            pstDEL.setTimestamp(2, oFecha);
                            pstDEL.setString(1, sId);
                            pstDEL.executeUpdate();
                        }

                    } else {
                        System.out.println("Status a otros");
                        if (rsOCS.getInt("statusid") == 1)
                        {
                            pstDEL.setTimestamp(2, oFecha);
                            pstDEL.setString(1, sId);
                            pstDEL.executeUpdate();
                        }
                    }
                    rsAbo.close();

                }
                rsOCS.close();
            }
            rs.close();

            // connP.rollback();
        } catch (SQLException | ClassNotFoundException sq) {
            sq.printStackTrace();
        }

    }

    private int LlamarLLamadaYacum(cRegistro oRegistro) {
        // TODO Auto-generated method stub
        try {
            // System.out.println("Entras");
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
            pstmtInsRallamada.setString(13, "22");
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

            pstGetLlamadasExport.setString(1, oRegistro.sId);
            pstGetLlamadasExport.setInt(2, 1);

            pstGetLlamadasExport.executeUpdate();
            //
            // RA_ACUMULADOS
            //
            // Llamada de datos
            if (oRegistro.iCodTipllamada == 8 || oRegistro.iCodTipllamada == 10) {
                pstmtUps.setInt(1, 0);
                pstmtUps.setInt(4, 0);
                pstmtUps.setInt(5, 1);
                pstmtUps.setLong(3, oRegistro.sDuracion2);

            } else if (oRegistro.iCodTipllamada == 9 || oRegistro.iCodTipllamada == 4 || oRegistro.iCodTipllamada == 3) {
                pstmtUps.setString(1, oRegistro.sDuracion);
                pstmtUps.setInt(4, 1);
                pstmtUps.setInt(5, 0);
                pstmtUps.setLong(3, 0);

            }

            else {
                pstmtUps.setString(1, oRegistro.sDuracion);
                pstmtUps.setInt(4, 1);
                pstmtUps.setInt(5, 0);
                pstmtUps.setLong(3, oRegistro.sDuracion2);

            }

            pstmtUps.setDouble(2, oRegistro.dPrecio);

            pstmtUps.setLong(6, oRegistro.lCodAbonado);
            pstmtUps.setString(7, oRegistro.sPeriodo);
            pstmtUps.setString(8, "22");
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
                } else if (oRegistro.iCodTipllamada == 9 || oRegistro.iCodTipllamada == 4 || oRegistro.iCodTipllamada == 3) {

                    pstmtAcu.setInt(5, 1);
                    pstmtAcu.setString(6, oRegistro.sDuracion);
                    pstmtAcu.setLong(8, 0);
                    pstmtAcu.setInt(9, 0);
                } else {
                    pstmtAcu.setInt(5, 1);
                    pstmtAcu.setString(6, oRegistro.sDuracion);
                    pstmtAcu.setLong(8, oRegistro.sDuracion2);
                    pstmtAcu.setInt(9, 0);
                }

                pstmtAcu.setDouble(7, oRegistro.dPrecio);

                pstmtAcu.setString(10, "22");

                pstmtAcu.executeUpdate();
            }

        } catch (SQLException a) {
            if (a.getErrorCode() == 1)
                return 3;
            System.out.println(oRegistro.sOrigen + ";" + oRegistro.sDestino + ";" + oRegistro.sFecha + ";" + oRegistro.sHora + ";"
                    + oRegistro.sDuracion + ";" + oRegistro.sDesDestino + ";" + oRegistro.dPrecio + " " + a.getErrorCode());
            a.printStackTrace();
            return 0; // Error
        }
        return 1; // Correcto
    }

    private int UpdateLlamadas(cRegistro oRegistro, long iCodCliente) {
        // TODO Auto-generated method stub
        try {

            pstGetLlamadas.setString(1, oRegistro.sId);
            ResultSet rsLL = pstGetLlamadas.executeQuery();

            if (rsLL.next()) {
                double oD = oRegistro.dPrecio - rsLL.getDouble("IMP_VENTA");

                pstLlamadasUpdate.setDouble(1, oRegistro.dPrecio);
                pstLlamadasUpdate.setString(2, oRegistro.sDesDestino);

                pstLlamadasUpdate.setString(3, oRegistro.sId);
                pstLlamadasUpdate.executeUpdate();

                pstAcumladosUpateTarif.setDouble(1, oD);
                pstAcumladosUpateTarif.setLong(2, oRegistro.lCodAbonado);
                pstAcumladosUpateTarif.setString(3, oRegistro.sPeriodo);
                pstAcumladosUpateTarif.setInt(4, rsLL.getInt("COD_TIPLLAMADA"));

                pstAcumladosUpateTarif.setLong(5, iCodCliente);
                pstAcumladosUpateTarif.executeUpdate();

                pstGetLlamadasExport.setString(1, oRegistro.sId);
                pstGetLlamadasExport.setInt(2, 2);

                System.out.println("BBB " + oRegistro.sId);

                int kk = pstGetLlamadasExport.executeUpdate();
                System.out.println("KKB " + kk);

            }
            rsLL.close();

        } catch (SQLException a) {
            if (a.getErrorCode() == 1 && (a.getMessage().contains("RA_LLAMADA") || a.getMessage().contains("PK_LLAMADA"))) {
                return 2;
            }

            System.out.println(oRegistro.sOrigen + ";" + oRegistro.sDestino + ";" + oRegistro.sFecha + ";" + oRegistro.sHora + ";"
                    + oRegistro.sDuracion + ";" + oRegistro.sDesDestino + ";" + oRegistro.dPrecio + " " + a.getErrorCode());
            a.printStackTrace();
            return 0; // Error
        }
        return 1; // Correcto
    }

    private int deleteLlamadas(cRegistro oRegistro) {
        // TODO Auto-generated method stub
        try {

            System.out.println(oRegistro.sId);
            pstGetLlamadas.setString(1, oRegistro.sId);
            ResultSet rsLL = pstGetLlamadas.executeQuery();

            if (rsLL.next()) {
                pstComproba.setLong(1, oRegistro.lCodCliente);
                pstComproba.setString(2, oRegistro.sPeriodo);
                pstComproba.setString(3, oRegistro.sPeriodo);

                ResultSet rsBI = pstComproba.executeQuery();

                if (rsBI.next()) {
                    if (rsBI.getInt(1) > 0) {
                        rsLL.close();
                        return 3;
                    }
                }
                rsBI.close();

                // double oD = rsLL.getDouble("IMP_VENTA") * -1;

                System.out.println("AAA " + oRegistro.sId);
                pstGetLlamadasExport.setString(1, oRegistro.sId);
                pstGetLlamadasExport.setInt(2, 3);
                int kk = pstGetLlamadasExport.executeUpdate();
                System.out.println("kk " + kk);

            } else {
                System.out.println("Nada");
            }
            rsLL.close();

        } catch (SQLException a) {
            a.printStackTrace();
            if (a.getErrorCode() == 1 && (a.getMessage().contains("RA_LLAMADA") || a.getMessage().contains("PK_LLAMADA"))) {
                return 2;
            }

            System.out.println(oRegistro.sOrigen + ";" + oRegistro.sDestino + ";" + oRegistro.sFecha + ";" + oRegistro.sHora + ";"
                    + oRegistro.sDuracion + ";" + oRegistro.sDesDestino + ";" + oRegistro.dPrecio + " " + a.getErrorCode());
            return 0; // Error
        }
        return 1; // Correcto
    }

}
