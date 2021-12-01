package es.gossan.proc.avatel.enlace.bi;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.TreeMap;

public class GetToP0 {

    class cRegistro {
        public BigDecimal impFacturable = new BigDecimal(0);

        public Double TipoIva;
        public int iCodConcepto;
        public String Canal = "";
        public String sAboPaquete = "";
        public String sCodProducto = "";
    }

    public static void main(String[] args) {
        GetToP0 oP0 = new GetToP0();
        try {
            oP0.exec(args);
        } catch (Exception a) {
            a.printStackTrace();
        }
    }

    public void exec(String[] args) {
        try {
            java.util.Properties p = new java.util.Properties();
            p.load(new FileInputStream(args[0]));

            // ORACLE CLIENTE
            Connection connOra = DriverManager.getConnection(p.getProperty("BD_ORACLE_GOSSAN")); // 1638 local
            connOra.setAutoCommit(true);

            // BD INTERMEDIA
            Connection connTab = DriverManager.getConnection(p.getProperty("BD_TABGOSSAN"));
            connTab.setAutoCommit(true);
            // BD LOG
            Connection connLog = DriverManager.getConnection(p.getProperty("BD_LOG"));
            connLog.setAutoCommit(true);

            PreparedStatement pstInsLog = connLog.prepareStatement("insert into P1_LOG (OperatorId,date) values (?,?) ");
            pstInsLog.setString(1, p.getProperty("OPERATORID"));
            Timestamp oT = new Timestamp(new java.util.Date().getTime());
            pstInsLog.setTimestamp(2, oT);
            pstInsLog.executeUpdate();

            PreparedStatement pstUpLog = connLog.prepareStatement("update P1_LOG set enddate=?, regcount=?  where operatorid =? and date=? ");

            PreparedStatement pstFact = connOra.prepareStatement(
                    "select rowid, num_FActinterno,COD_CLIENTE,FEC_EMISION from bi_factura where fec_emision < sysdate-1 and ind_pacontable=0 and num_Factinterno=8719477");
            PreparedStatement pstUp = connOra.prepareStatement("UPDATE bi_factura set ind_pacontable=1, TXT_FICHERO_CONTA where ROWID=?");

            // Comercial
            PreparedStatement pstAbo = connOra.prepareStatement(
                    "SELECT cod_comercial FROM CC_ABONADOS A_ WHERE cod_abonado=? and A_.COD_SEC = (SELECT MAX (COD_SEC) FROM CC_ABONADOS WHERE COD_ABONADO = A_.cod_abonado)");

            PreparedStatement pstCom = connOra.prepareStatement("select cod_comercial,TXT_NOMBRE FROM MK_COMERCIAL ");
            TreeMap<String, String> mpComerciales = new TreeMap<String, String>();
            ResultSet rsCom = pstCom.executeQuery();
            while (rsCom.next())
                mpComerciales.put(rsCom.getString("cod_comercial"), rsCom.getString("TXT_NOMBRE"));
            rsCom.close();

            // Cliente para la categoria del cliente
            PreparedStatement pstCliente = connOra.prepareStatement(
                    "SELECT cod_catcliente FROM CC_CLIENTES B_ WHERE B_.cod_cliente=? and B_.COD_SEC = (SELECT MAX (COD_SEC) FROM CC_CLIENTES WHERE COD_CLIENTE = B_.COD_CLIENTE)");
            PreparedStatement pstCatClie = connOra.prepareStatement("SELECT COD_CAT_CLIENTE, TXT_CAT_CLIENTE FROM CC_CAT_CLIENTE");

            TreeMap<String, String> mpCatCliente = new TreeMap<String, String>();
            ResultSet rsCat = pstCatClie.executeQuery();
            while (rsCat.next())
                mpCatCliente.put(rsCat.getString("cod_cat_cliente"), rsCat.getString("TXT_CAT_CLIENTE"));
            rsCat.close();

            PreparedStatement pstConceptos = connOra.prepareStatement("SELECT COD_CONCEPTO, TXT_CONCEPTO FROM BI_CONCEPTOS");
            TreeMap<String, String> mpConceptos = new TreeMap<String, String>();
            ResultSet rsConceptos = pstConceptos.executeQuery();
            while (rsConceptos.next())
                mpConceptos.put(rsConceptos.getString("COD_CONCEPTO"), rsConceptos.getString("TXT_CONCEPTO"));
            rsConceptos.close();

            PreparedStatement pstProductos = connOra.prepareStatement("SELECT COD_PRODUCTO, DES_PRODUCTO FROM GE_PRODUCTO");
            TreeMap<String, String> mpProductos = new TreeMap<String, String>();
            ResultSet rsProductos = pstProductos.executeQuery();
            while (rsProductos.next())
                mpProductos.put(rsProductos.getString("COD_PRODUCTO"), rsProductos.getString("DES_PRODUCTO"));
            rsProductos.close();

            PreparedStatement pstPaquete = connOra.prepareStatement("SELECT COD_PAQUETE, TXT_PAQUETE,cod_producto FROM mk_paquetes");
            TreeMap<String, String> mpPaquetes = new TreeMap<String, String>();
            ResultSet rsPaquetes = pstPaquete.executeQuery();
            while (rsPaquetes.next())
                mpPaquetes.put(rsPaquetes.getString("COD_PAQUETE"), rsPaquetes.getString("TXT_PAQUETE") + ";" + rsPaquetes.getString("cod_producto"));
            rsPaquetes.close();

            PreparedStatement pstFCon = connOra.prepareStatement(
                    "SELECT imp_facturable, cod_concepto,tip_Concepto,TXT_RELACION, TXT_RELACION_2,prc_impuesto,ind_orden,cod_abonado, "
                            + "IND_DEBE, cod_producto " + //
                            " FROM BI_FACTURA_CONCEPTO   " + //
                            " WHERE  num_factinterno=? and tip_Concepto in (3,1) order by tip_concepto asc");

            PreparedStatement pstFAbo = connOra
                    .prepareStatement("SELECT cod_paqueteservicio FROM BI_FACTURA_ABONADOS   WHERE  num_factinterno=? and cod_abonado=?");

            PreparedStatement p0ins = connTab.prepareStatement(
                    "insert into P0_INT_FAC_NAV (ZONA,FEC_EMISION,CODIGO_SOCIEDAD,FECHA_DOCUMENTO,FECHA_REGISTRO_CONTABLE,SECCION_TIPO_OPERACION,TIPO_MOVIMIENTO,CENTRO_COSTE,CANAL,TXT_CAT_CLIENTE,IMP_CONCEPTOS,COD_CONCEPTO,TXT_CONCEPTO,COD_PAQUETE,TXT_PAQUETE,COD_PRODUCTO_CONCEPTO,DES_PRODUCTO_CONCEPTO,COD_PRODUCTO_PAQUETE,DES_PRODUCTO_PAQUETE,TIPO_IVA,CUOTA_IVA,COD_CLIENTE) "
                            + " values (?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?)");

            ResultSet rsF = pstFact.executeQuery();
            int iCont = 0;
            while (rsF.next()) {

                pstFCon.setLong(1, rsF.getLong("NUM_FACTINTERNO"));
                ResultSet rsC = pstFCon.executeQuery();
                TreeMap<String, cRegistro> mpFConc = new TreeMap<String, cRegistro>();
                TreeMap<String, String> mpFimp = new TreeMap<String, String>();
                String sCatCliente = "";
                pstCliente.setLong(1, rsF.getLong("COD_CLIENTE"));
                ResultSet rsCCCli = pstCliente.executeQuery();
                if (rsCCCli.next()) {
                    sCatCliente = mpCatCliente.get(rsCCCli.getString("cod_catcliente"));
                }
                rsCCCli.close();

                while (rsC.next()) {
                    String sAboPaquete = "";
                    String sCodComercial = "";
                    String sCodProducto = "";

                    if (rsC.getInt("tip_Concepto") == 1) // Impuesto
                    {
                        String sTxtRelaciones = rsC.getString("TXT_RELACION");
                        if (rsC.getString("TXT_RELACION_2") != null)
                            sTxtRelaciones += rsC.getString("TXT_RELACION_2");

                        String[] sTxtRel = sTxtRelaciones.split("///IMP///");
                        for (int i = 0; i < sTxtRel.length; i++) {
                            mpFimp.put(sTxtRel[i], rsC.getString("prc_impuesto"));
                        }
                    } else {
                        pstFAbo.setLong(1, rsF.getLong("NUM_FACTINTERNO"));
                        pstFAbo.setLong(2, rsC.getLong("COD_ABONADO"));
                        ResultSet rsAbo = pstFAbo.executeQuery();
                        if (rsAbo.next())
                            sAboPaquete = rsAbo.getString("cod_paqueteservicio");

                        rsAbo.close();

                        pstAbo.setLong(1, rsC.getLong("COD_ABONADO"));
                        ResultSet rsCCAbo = pstAbo.executeQuery();
                        if (rsCCAbo.next()) {
                            sCodComercial = rsCCAbo.getString("cod_comercial");
                        }
                        rsCCAbo.close();

                        sCodProducto = rsC.getString("cod_producto");
                    }
                    String sCodConcepto = rsC.getString("COD_CONCEPTO");

                    cRegistro oReg = mpFConc.get(sCodConcepto + ";" + sAboPaquete);
                    if (oReg == null) {
                        oReg = new cRegistro();

                        if (rsC.getInt("tip_Concepto") == 1) // Impuesto
                        {
                            oReg.TipoIva = new Double(0);
                        } else
                            oReg.TipoIva = new Double(mpFimp.get(rsC.getString("IND_ORDEN")));
                        oReg.sCodProducto = rsC.getString("cod_producto");
                    }
                    if (rsC.getInt("IND_DEBE") == 0)
                        oReg.impFacturable = oReg.impFacturable.subtract(new BigDecimal(rsC.getDouble("imp_facturable")));
                    else
                        oReg.impFacturable = oReg.impFacturable.add(new BigDecimal(rsC.getDouble("imp_facturable")));

                    oReg.sAboPaquete = sAboPaquete;
                    oReg.iCodConcepto = rsC.getInt("cod_concepto");
                    oReg.Canal = mpComerciales.get(sCodComercial);

                    mpFConc.put(sCodConcepto + ";" + sAboPaquete, oReg);

                }
                rsC.close();

                for (String treeKey : mpFConc.keySet()) {
                    cRegistro oReg = mpFConc.get(treeKey);
                    oReg.impFacturable = oReg.impFacturable.setScale(6, BigDecimal.ROUND_HALF_EVEN);
                    String[] sPaquete = { "", "" };
                    if (oReg.sAboPaquete != null) {
                        String sPaquete2 = mpPaquetes.get(oReg.sAboPaquete);
                        if (sPaquete2 != null)
                            sPaquete = sPaquete2.split(";");
                    }

                    System.out.println(rsF.getString("COD_CLIENTE") + ";" + oReg.Canal + ";" + sCatCliente + ";"
                            + mpConceptos.get("" + oReg.iCodConcepto) + ";" + oReg.iCodConcepto + ";" + oReg.sAboPaquete + ";" + sPaquete[0] + ";"
                            + mpProductos.get(oReg.sCodProducto) + ";" + oReg.sCodProducto + ";" + mpProductos.get(sPaquete[1]) + ";" + sPaquete[1]
                            + ";" + rsF.getString("FEC_EMISION") + ";" + oReg.impFacturable + ";"
                            + oReg.impFacturable.multiply(new BigDecimal(oReg.TipoIva / 100)).setScale(6, BigDecimal.ROUND_HALF_EVEN) + ";"
                            + oReg.TipoIva);
                    p0ins.setString(1, p.getProperty("ZONA"));
                    p0ins.setDate(2, rsF.getDate("FEC_EMISION"));
                    p0ins.setString(3, p.getProperty("CODIGO_SOCIEDAD"));
                    p0ins.setDate(4, rsF.getDate("FEC_EMISION"));
                    p0ins.setDate(5, rsF.getDate("FEC_EMISION"));
                    p0ins.setString(6, p.getProperty("SECCION_TIPO_OPERACION"));
                    p0ins.setString(7, p.getProperty("TIPO_MOVIMIENTO"));
                    p0ins.setString(8, p.getProperty("CENTRO_COSTE"));
                    p0ins.setString(9, oReg.Canal);
                    p0ins.setString(10, sCatCliente);
                    p0ins.setDouble(11, oReg.impFacturable.doubleValue());
                    p0ins.setLong(12, oReg.iCodConcepto);
                    p0ins.setString(13, mpConceptos.get("" + oReg.iCodConcepto));
                    p0ins.setLong(14, new Long(oReg.sAboPaquete).longValue());
                    p0ins.setString(15, sPaquete[0]);
                    p0ins.setLong(16, new Long(oReg.sCodProducto).longValue());
                    p0ins.setString(17, mpProductos.get(oReg.sCodProducto));
                    p0ins.setLong(18, new Long(sPaquete[1]).longValue());
                    p0ins.setString(19, mpProductos.get(sPaquete[1]));
                    p0ins.setDouble(20, oReg.TipoIva);
                    p0ins.setDouble(21,
                            (oReg.impFacturable.multiply(new BigDecimal(oReg.TipoIva / 100)).setScale(6, BigDecimal.ROUND_HALF_EVEN)).doubleValue());
                    p0ins.setLong(22, rsF.getLong("COD_CLIENTE"));

                    p0ins.executeUpdate();

                }
                iCont++;
                pstUp.setString(1, rsF.getString("ROWID"));
                // pstUp.executeUpdate();
            }
            rsF.close();

            pstUpLog.setString(3, p.getProperty("OPERATORID"));
            Timestamp oTfin = new Timestamp(new java.util.Date().getTime());
            pstUpLog.setTimestamp(1, oTfin);
            pstUpLog.setInt(2, iCont);
            pstUpLog.setTimestamp(4, oT);
            pstUpLog.executeUpdate();

        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }
    }

}
