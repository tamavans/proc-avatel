package es.gossan.proc.avatel.enlace.bi;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class GoToNavisionFile {

    public static void main(String[] args) {
        GoToNavisionFile oP0 = new GoToNavisionFile();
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

            // BD INTERMEDIA
            Connection connTab = DriverManager.getConnection(p.getProperty("BD_TABGOSSAN"));
            connTab.setAutoCommit(true);
            // BD LOG
            Connection connLog = DriverManager.getConnection(p.getProperty("BD_LOG"));
            connLog.setAutoCommit(true);
            PreparedStatement pstControl = connLog.prepareStatement("select nextval('id_control_procesos') ");
            ResultSet rs = pstControl.executeQuery();
            long lControl = 0;
            if (rs.next())
                lControl = rs.getLong(1);
            rs.close();

            PreparedStatement pstInsLog = connLog.prepareStatement("insert into P6_LOG (date, idcontrol) values (?,?) ");
            pstInsLog.setLong(2, lControl);
            Timestamp oT = new Timestamp(new java.util.Date().getTime());
            pstInsLog.setTimestamp(1, oT);
            pstInsLog.executeUpdate();

            PreparedStatement pstUpLog = connLog.prepareStatement("update P6_LOG set enddate=?, regcount=?  where date =? and idcontrol=? ");

            PreparedStatement p1 = connTab.prepareStatement("SELECT" + "    P0.ZONA AS ZONA," + "    P0.FEC_EMISION AS FEC_EMISION,"
                    + "   P0.CODIGO_SOCIEDAD AS CODIGO_SOCIEDAD," + "    P0.FECHA_DOCUMENTO AS FECHA_DOCUMENTO, "
                    + "    P0.FECHA_REGISTRO_CONTABLE AS FECHA_REGISTRO_CONTABLE, " + "    P0.SECCION_TIPO_OPERACION AS SECCION_TIPO_OPERACION, "
                    + "    P0.TIPO_MOVIMIENTO AS TIPO_MOVIMIENTO, " + "    P0.CENTRO_COSTE AS CENTRO_COSTE, " + "    P0.CANAL AS CANAL, "
                    + "    P0.TXT_CAT_CLIENTE AS TXT_CAT_CLIENTE," + "P0.IMP_CONCEPTOS AS IMP_CONCEPTOS, " + "    P0.COD_CONCEPTO AS COD_CONCEPTO,"
                    + "    P0.TXT_CONCEPTO AS TXT_CONCEPTO," + "    P0.COD_PAQUETE AS COD_PAQUETE, " + "    P0.TXT_PAQUETE AS TXT_PAQUETE,"
                    + "    P0.COD_PRODUCTO_CONCEPTO AS COD_PRODUCTO_CONCEPTO, " + "    P0.DES_PRODUCTO_CONCEPTO AS DES_PRODUCTO_CONCEPTO, "
                    + "    P0.COD_PRODUCTO_PAQUETE AS COD_PRODUCTO_PAQUETE, " + "    P0.DES_PRODUCTO_PAQUETE AS DES_PRODUCTO_PAQUETE,"
                    + "    P0.TIPO_IVA AS TIPO_IVA," + "    P0.CUOTA_IVA AS CUOTA_IVA," + "    P0.COD_CLIENTE AS COD_CLIENTE,"
                    + "    (SELECT MAX(B.A) FROM"
                    + "   (SELECT COD_CLIENTE, MAX(RP.TIPO_CONTRATO) AS A FROM P0_INT_FAC_NAV P0 JOIN REPERCUTE_PRODUCTO RP ON RP.GOSSAN=P0.ZONA AND P0.COD_PAQUETE=RP.COD_PAQUETE  WHERE COD_CLIENTE='15877' GROUP BY COD_CLIENTE) B )AS TIPO_CONTRATO_CONVERGENTE"
                    + "   FROM P0_INT_FAC_NAV P0 LEFT JOIN  REPERCUTE_PRODUCTO RP ON RP.GOSSAN=P0.ZONA AND P0.COD_PAQUETE=RP.COD_PAQUETE  ");

            PreparedStatement p1ins = connTab.prepareStatement(
                    "insert into P1_INT_FAC_NAV (ZONA,FEC_EMISION,CODIGO_SOCIEDAD,FECHA_DOCUMENTO,FECHA_REGISTRO_CONTABLE,SECCION_TIPO_OPERACION,TIPO_MOVIMIENTO,CENTRO_COSTE,CANAL,TXT_CAT_CLIENTE,IMP_CONCEPTOS,COD_CONCEPTO,TXT_CONCEPTO,COD_PAQUETE,TXT_PAQUETE,COD_PRODUCTO_CONCEPTO,DES_PRODUCTO_CONCEPTO,COD_PRODUCTO_PAQUETE,DES_PRODUCTO_PAQUETE,TIPO_IVA,CUOTA_IVA,COD_CLIENTE,TIPO_CONTRATO_CONVERGENTE) "
                            + " values (?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?)");
            // Comercial
            rs = p1.executeQuery();
            while (rs.next()) {
                p1ins.setString(1, rs.getString(1));
                p1ins.setDate(2, rs.getDate(2));
                p1ins.setString(3, rs.getString(3));
                p1ins.setDate(4, rs.getDate(4));
                p1ins.setDate(5, rs.getDate(5));
                p1ins.setString(6, rs.getString(6));
                p1ins.setString(7, rs.getString(7));
                p1ins.setString(8, rs.getString(8));
                p1ins.setString(9, rs.getString(9));
                p1ins.setString(10, rs.getString(10));
                p1ins.setDouble(11, rs.getDouble(11));
                p1ins.setDouble(12, rs.getDouble(12));
                p1ins.setString(13, rs.getString(13));
                p1ins.setDouble(14, rs.getDouble(14));
                p1ins.setString(15, rs.getString(15));
                p1ins.setDouble(16, rs.getDouble(16));
                p1ins.setString(17, rs.getString(17));
                p1ins.setDouble(18, rs.getDouble(18));
                p1ins.setString(19, rs.getString(19));
                p1ins.setDouble(20, rs.getDouble(20));
                p1ins.setDouble(21, rs.getDouble(21));
                p1ins.setDouble(22, rs.getDouble(22));
                p1ins.setDouble(23, rs.getDouble(23));
                p1ins.executeUpdate();
            }
            rs.close();

            PreparedStatement p2 = connTab.prepareStatement("select    P1.ZONA AS ZONA,"//
                    + "    P1.FEC_EMISION AS FEC_EMISION,"//
                    + "    P1.CODIGO_SOCIEDAD AS CODIGO_SOCIEDAD, " //
                    + "    P1.FECHA_DOCUMENTO AS FECHA_DOCUMENTO, "//
                    + "    P1.FECHA_REGISTRO_CONTABLE AS FECHA_REGISTRO_CONTABLE," //
                    + "    P1.SECCION_TIPO_OPERACION AS SECCION_TIPO_OPERACION," //
                    + "    P1.TIPO_MOVIMIENTO AS TIPO_MOVIMIENTO," //
                    + "    P1.CENTRO_COSTE AS CENTRO_COSTE," //
                    + "    (CASE WHEN CANAL LIKE 'CC-%' or CANAL LIKE 'STREAM' then '10' else"
                    + "                    CASE WHEN  CANAL LIKE 'WEB%' THEN '20' else"
                    + "                        CASE WHEN  CANAL LIKE 'T-%' THEN '30' else"
                    + "                            CASE WHEN CANAL LIKE 'E-%' THEN '40' else   "
                    + "                                CASE WHEN  CANAL LIKE 'ADM%' or CANAL LIKE 'I-%'  THEN '50'  elSE"
                    + "                                '99'" + "            END END END END END ) AS " + "    CANAL, "
                    + "    CC.COD_CAT_CLIENTE AS TXT_CAT_CLIENTE, " // 10
                    + "    P1.COD_PAQUETE AS COD_PAQUETE," // 11
                    + "    P1.TXT_PAQUETE AS TXT_PAQUETE,"//
                    + "    P1.COD_PRODUCTO_CONCEPTO AS COD_PRODUCTO_CONCEPTO," //
                    + "    P1.DES_PRODUCTO_CONCEPTO AS DES_PRODUCTO_CONCEPTO," //
                    + "    P1.DES_PRODUCTO_PAQUETE AS DES_PRODUCTO_PAQUETE," //
                    + "    P1.COD_PRODUCTO_PAQUETE AS COD_PRODUCTO_PAQUETE," // 16

                    + "    RP.COD_DETALLE_PRODUCTO AS COD_PRODUCTO_RP," //
                    + "    DP.TECNOLOGIA AS TECNOLOGIA," //
                    + "    DP.PORCENTAJE AS PORCENTAJE," // 19
                    + "    P1.TIPO_IVA AS TIPO_IVA," //
                    + "    P1.CUOTA_IVA AS CUOTA_IVA," //
                    + "    S.CODIGO_SOCIEDAD AS CODIGO_EMPRESA_GRUPO,"// 22
                    + "     P1.TIPO_CONTRATO_CONVERGENTE AS TIPO_CONTRATO_CONVERGENTE ,"// 23
                    + "    CASE WHEN S.CUENTA_BALANCE IS NULL THEN '43000000' ELSE S.CUENTA_BALANCE END AS CUENTA_BALANCE,"// 24
                    + "    SUM(P1.IMP_CONCEPTOS) AS IMPORTE" //

                    + " FROM TABGOSSAN.P1_INT_FAC_NAV P1"
                    + "     LEFT JOIN TABGOSSAN.REPERCUTE_PRODUCTO RP ON RP.GOSSAN=P1.ZONA AND  RP.COD_PAQUETE=P1.COD_PAQUETE AND COD_PRODUCTO_CONCEPTO=8 "
                    + "     LEFT JOIN TABGOSSAN.DETALLE_PRODUCTO DP ON DP.COD_DETALLE_PRODUCTO=RP.COD_DETALLE_PRODUCTO"
                    + "     LEFT JOIN SOCIEDAD S ON S.COD_CLIENTE=P1.COD_CLIENTE"
                    + "LEFT JOIN CATEGORIA_CLIENTE CC ON CC.TXT_CAT_CLIENTE=P1.TXT_CAT_CLIENTE" + "GROUP BY " + "    P1.ZONA," + "    P1.FEC_EMISION,"
                    + "    P1.CODIGO_SOCIEDAD, " + "    P1.FECHA_DOCUMENTO, " + "    P1.FECHA_REGISTRO_CONTABLE," + "    P1.SECCION_TIPO_OPERACION,"
                    + "    P1.TIPO_MOVIMIENTO," + "    P1.CENTRO_COSTE," + "    (CASE WHEN CANAL LIKE 'CC-%' or CANAL LIKE 'STREAM' then '10' else"
                    + "                    CASE WHEN  CANAL LIKE 'WEB%' THEN '20' else"
                    + "                        CASE WHEN  CANAL LIKE 'T-%' THEN '30' else"
                    + "                            CASE WHEN CANAL LIKE 'E-%' THEN '40' else   "
                    + "                                CASE WHEN  CANAL LIKE 'ADM%' or CANAL LIKE 'I-%'  THEN '50'  elSE"
                    + "                                '99'" + "            END END END END END ), " + "    CC.COD_CAT_CLIENTE, "
                    + "    P1.TXT_PAQUETE," + "    P1.COD_PAQUETE," + "    P1.COD_PRODUCTO_CONCEPTO," + "    P1.DES_PRODUCTO_CONCEPTO,"
                    + "    P1.DES_PRODUCTO_PAQUETE," + "    P1.COD_PRODUCTO_PAQUETE," + "    RP.COD_DETALLE_PRODUCTO," + "    DP.TECNOLOGIA,"
                    + "    DP.PORCENTAJE," + "    P1.TIPO_IVA," + "    P1.CUOTA_IVA," + "    S.CODIGO_SOCIEDAD," + "    S.CUENTA_BALANCE,"
                    + "    P1.TIPO_CONTRATO_CONVERGENTE");

            PreparedStatement p2ins = connTab.prepareStatement(
                    "insert into P2_INT_FAC_NAV (ZONA,FECHA_DOCUMENTO,CODIGO_SOCIEDAD,FECHA_DOCUMENTO,FECHA_REGISTRO_CONTABLE,SECCION_TIPO_OPERACION,"
                            + "TIPO_MOVIMIENTO,CENTRO_COSTE,CANAL,TXT_CAT_CLIENTE,COD_PAQUETE,TXT_PAQUETE,COD_PRODUCTO_CONCEPTO,DES_PRODUCTO_CONCEPTO,"
                            + "DES_PRODUCTO_PAQUETE, COD_PRODUCTO_PAQUETE, COD_PRODUCTO_RP,TECNOLOGIA,PORCENTAJE,TIPO_IVA, CUOTA_IVA,CODIGO_EMPRESA_GRUPO, "//
                            + " TIPO_CONTRATO_CONVERGENTE,CUENTA_BALANCE,IMPORTE ) "
                            + " values (?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?)");

            // Comercial
            rs = p2.executeQuery();
            while (rs.next()) {
                for (int i = 1; i < 30; i++)
                    p2ins.setObject(i, rs.getObject(i));

                p2ins.executeUpdate();
            }
            rs.close();

            PreparedStatement p3 = connTab.prepareStatement("  SELECT     P2.ZONA AS ZONA," //
                    + "    P2.CODIGO_SOCIEDAD AS CODIGO_SOCIEDAD, " //

                    + "    P2.FECHA_DOCUMENTO AS FECHA_DOCUMENTO, " //
                    + "    P2.FECHA_REGISTRO_CONTABLE AS FECHA_REGISTRO_CONTABLE," //
                    + "    P2.SECCION_TIPO_OPERACION AS SECCION_TIPO_OPERACION," // 5
                    + "    P2.TIPO_MOVIMIENTO AS TIPO_MOVIMIENTO," //
                    + "    P2.CENTRO_COSTE AS CENTRO_COSTE," // 7
                    + "    P2.CANAL AS CANAL, " //
                    + "    P2.TXT_CAT_CLIENTE AS TXT_CAT_CLIENTE, " // 9
                    + "    P2.TXT_PAQUETE AS TXT_PAQUETE," // 10
                    + "    P2.COD_PAQUETE AS COD_PAQUETE,"//
                    + "    P2.COD_PRODUCTO_CONCEPTO AS COD_PRODUCTO_CONCEPTO," //
                    + "    P2.DES_PRODUCTO_CONCEPTO AS DES_PRODUCTO_CONCEPTO,"//
                    + "    P2.COD_PRODUCTO_PAQUETE AS COD_PRODUCTO_PAQUETE," // 14
                    + "    P2.DES_PRODUCTO_PAQUETE AS DES_PRODUCTO_PAQUETE,"// 15
                    + "    P2.COD_PRODUCTO_RP AS COD_PRODUCTO_RP," //
                    + "    P2.TECNOLOGIA," //
                    + "    P2.PORCENTAJE," //
                    + "    P2.IMPORTE," // 19
                    + "    P2.TIPO_IVA AS TIPO_IVA,"// 20
                    + "    CASE WHEN PORCENTAJE IS NULL THEN CUOTA_IVA ELSE (P2.CUOTA_IVA*P2.PORCENTAJE)/100 END AS CUOTA_IVA,"//
                    + "    CASE WHEN PORCENTAJE IS NULL THEN DES_PRODUCTO_CONCEPTO ELSE TECNOLOGIA END AS PRODUCTO_FIN,"//
                    + "    CASE WHEN PORCENTAJE IS NULL THEN IMPORTE ELSE IMPORTE*PORCENTAJE/100 END AS IMPORTE_FIN," //
                    + "    P2.CODIGO_EMPRESA_GRUPO,"// 24
                    + "    P2.CUENTA_BALANCE," // 25
                    + "    P2.TIPO_CONTRATO_CONVERGENTE AS TIPO_CONTRATO_CONVERGENTE," // 26
                    + "    CASE WHEN RP.GOSSAN is not null then rp.tipo_contrato else pc.tipo_contrato enD as TIPO_CONTRATO"// 27
                    + "    FROM TABGOSSAN.P2_INT_FAC_NAV P2"
                    + "     LEFT JOIN TABGOSSAN.REPERCUTE_PRODUCTO RP ON RP.GOSSAN=P2.ZONA AND  RP.COD_PAQUETE=P2.COD_PAQUETE "
                    + "     LEFT JOIN TABGOSSAN.PRODUCTO_TIPO_CONTRATO PC ON PC.GOSSAN=P2.ZONA AND  PC.COD_PRODUCTO=P2.COD_PRODUCTO_PAQUETE");

            PreparedStatement p3ins = connTab.prepareStatement(
                    "insert into P3_INT_FAC_NAV (ZONA,CODIGO_SOCIEDAD,FECHA_DOCUMENTO,FECHA_REGISTRO_CONTABLE,SECCION_TIPO_OPERACION,"
                            + "TIPO_MOVIMIENTO,CENTRO_COSTE,CANAL,TXT_CAT_CLIENTE,TXT_PAQUETE,COD_PAQUETE,COD_PRODUCTO_CONCEPTO,DES_PRODUCTO_CONCEPTO,"
                            + "COD_PRODUCTO_PAQUETE, DES_PRODUCTO_PAQUETE, COD_PRODUCTO_RP,TECNOLOGIA,PORCENTAJE,IMPORTE,TIPO_IVA, CUOTA_IVA,PRODUCTO_FIN, "
                            + "IMPORTE_FIN, CODIGO_EMPRESA_GRUPO,CUENTA_BALANCE "//
                            + " TIPO_CONTRATO_CONVERGENTE,TIPO_CONTRATO ) " + " values (?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?)");
            // Comercial
            rs = p3.executeQuery();
            while (rs.next()) {
                for (int i = 1; i < 28; i++)
                    p3ins.setObject(i, rs.getObject(i));

                p3ins.executeUpdate();
            }
            rs.close();

            PreparedStatement p4 = connTab.prepareStatement("SELECT   P3.ZONA AS ZONA," //
                    + "    P3.CODIGO_SOCIEDAD AS CODIGO_SOCIEDAD, " //
                    + "    P3.FECHA_DOCUMENTO AS FECHA_DOCUMENTO, " //
                    + "    P3.FECHA_REGISTRO_CONTABLE AS FECHA_REGISTRO_CONTABLE," //
                    + "    P3.SECCION_TIPO_OPERACION AS SECCION_TIPO_OPERACION," // 5
                    + "    P3.TIPO_MOVIMIENTO AS TIPO_MOVIMIENTO," //
                    + "    P3.CENTRO_COSTE AS CENTRO_COSTE," //
                    + "    P3.CANAL AS CANAL, " //
                    + "    P3.TXT_CAT_CLIENTE AS TXT_CAT_CLIENTE, " //
                    + "    P3.TXT_PAQUETE AS TXT_PAQUETE," // 10
                    + "    P3.COD_PAQUETE AS COD_PAQUETE," //
                    + "    P3.COD_PRODUCTO_CONCEPTO AS COD_PRODUCTO_CONCEPTO," //
                    + "    P3.DES_PRODUCTO_CONCEPTO AS DES_PRODUCTO_CONCEPTO,"//
                    + "    P3.COD_PRODUCTO_PAQUETE AS COD_PRODUCTO_PAQUETE," //
                    + "    P3.DES_PRODUCTO_PAQUETE AS DES_PRODUCTO_PAQUETE," // 15
                    + "    P3.COD_PRODUCTO_RP AS COD_PRODUCTO_RP," //
                    + "    P3.TECNOLOGIA," //
                    + "    P3.PORCENTAJE," //
                    + "    P3.IMPORTE," //
                    + "    P3.PRODUCTO_FIN," // 20
                    + "    P3.IMPORTE_FIN," //
                    + "    P3.TIPO_IVA AS TIPO_IVA," //
                    + "    P3.TIPO_CONTRATO_CONVERGENTE,"//
                    + "    P3.TIPO_CONTRATO AS TIPO_CONTRATO," //
                    + "    P3.CUOTA_IVA AS CUOTA_IVA," // 25
                    + "    P3.CODIGO_EMPRESA_GRUPO," //
                    + "    P3.CUENTA_BALANCE," //
                    + "    (CASE WHEN P3.COD_PRODUCTO_PAQUETE='8' AND P3.COD_PRODUCTO_CONCEPTO IN (3,8,2,9) THEN 'SERVICIO DE SUSCRIPCION DE CUOTA MENSUAL' else P3.PRODUCTO_FIN END) AS CONCEPTO_CONTABLE"
                    + " FROM TABGOSSAN.P3_INT_FAC_NAV P3");
            PreparedStatement p4ins = connTab.prepareStatement(
                    "insert into P4_INT_FAC_NAV (ZONA,CODIGO_SOCIEDAD, FECHA_DOCUMENTO, FECHA_REGISTRO_CONTABLE, SECCION_TIPO_OPERACION, "//
                            + " TIPO_MOVIMIENTO,CENTRO_COSTE,CANAL, TXT_CAT_CLIENTE, TXT_PAQUETE,"
                            + " COD_PAQUETE, COD_PRODUCTO_CONCEPTO,DES_PRODUCTO_CONCEPTO,COD_PRODUCTO_PAQUETE,DES_PRODUCTO_PAQUETE, "
                            + " COD_PRODUCTO_RP, TECNOLOGIA, PORCENTAJE,  IMPORTE, PRODUCTO_FIN, " //
                            + " IMPORTE_FIN, TIPO_IVA, TIPO_CONTRATO_CONVERGENTE, TIPO_CONTRATO,CUOTA_IVA, " //
                            + " CODIGO_EMPRESA_GRUPO, CUENTA_BALANCE,  CONCEPTO_CONTABLE ) "
                            + " values (?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,? ,?)");

            // Comercial
            rs = p4.executeQuery();
            while (rs.next()) {
                for (int i = 1; i < 29; i++)
                    p4ins.setObject(i, rs.getObject(i));
                p4ins.executeUpdate();
            }
            rs.close();
            PreparedStatement p5 = connTab.prepareStatement("SELECT    P4.ZONA AS ZONA," //
                    + "    P4.CODIGO_SOCIEDAD AS CODIGO_SOCIEDAD, " //
                    + "    P4.FECHA_DOCUMENTO AS FECHA_DOCUMENTO, " //
                    + "    P4.FECHA_REGISTRO_CONTABLE AS FECHA_REGISTRO_CONTABLE," //
                    + "    P4.SECCION_TIPO_OPERACION AS SECCION_TIPO_OPERACION," // 5
                    + "    P4.TIPO_MOVIMIENTO AS TIPO_MOVIMIENTO,"//
                    + "    P4.CENTRO_COSTE AS CENTRO_COSTE,"//
                    + "    P4.CANAL AS CANAL, "//
                    + "    P4.TXT_CAT_CLIENTE AS TXT_CAT_CLIENTE, "//
                    + "    P4.TXT_PAQUETE AS TXT_PAQUETE,"// 10
                    + "    P4.COD_PAQUETE AS COD_PAQUETE," //
                    + "    P4.COD_PRODUCTO_CONCEPTO AS COD_PRODUCTO_CONCEPTO," //
                    + "    P4.DES_PRODUCTO_CONCEPTO AS DES_PRODUCTO_CONCEPTO,"//
                    + "    P4.COD_PRODUCTO_PAQUETE AS COD_PRODUCTO_PAQUETE," //
                    + "    P4.DES_PRODUCTO_PAQUETE AS DES_PRODUCTO_PAQUETE,"// 15
                    + "    P4.COD_PRODUCTO_RP AS COD_PRODUCTO_RP," //
                    + "    P4.TECNOLOGIA," //
                    + "    P4.PORCENTAJE," //
                    + "    P4.IMPORTE," //
                    + "    P4.PRODUCTO_FIN," // 20
                    + "    P4.IMPORTE_FIN," //
                    + "    P4.TIPO_IVA AS TIPO_IVA," //
                    + "    P4.CUOTA_IVA AS CUOTA_IVA,"//
                    + "    P4.CUENTA_BALANCE," //
                    + "    P4.CONCEPTO_CONTABLE," // 25
                    + "    C.CUENTA AS CUENTA," + "    P4.CODIGO_EMPRESA_GRUPO AS CODIGO_EMPRESA_GRUPO," //
                    + "    CC.CONTABILIDAD_PRODUCTO AS CONTABILIDAD_PRODUCTO,"//
                    + "    P4.TIPO_CONTRATO_CONVERGENTE AS TIPO_CONTRATO_CONVERGENTE,"//
                    + " CASE WHEN P4.TIPO_CONTRATO IS NULL THEN 99 ELSE P4.TIPO_CONTRATO END AS TIPO_CONTRATO" // 30
                    + " FROM TABGOSSAN.P4_INT_FAC_NAV P4"
                    + " LEFT JOIN TABGOSSAN.CUENTA_CONTABLE C ON C.ZONA=P4.ZONA AND C.CONCEPTO_CONTABLE=P4.CONCEPTO_CONTABLE"
                    + " LEFT JOIN TABGOSSAN.CUENTA_CONTABLE CC ON CC.ZONA=P4.ZONA AND CC.CONCEPTO_CONTABLE=P4.PRODUCTO_FIN");

            // Comercial
            rs = p5.executeQuery();

            PreparedStatement p5ins = connTab.prepareStatement(
                    "insert into P5_INT_FAC_NAV ( ZONA,CODIGO_SOCIEDAD, FECHA_DOCUMENTO, FECHA_REGISTRO_CONTABLE,SECCION_TIPO_OPERACION,"
                            + " TIPO_MOVIMIENTO,CENTRO_COSTE,CANAL, TXT_CAT_CLIENTE, TXT_PAQUETE,"
                            + " COD_PAQUETE,COD_PRODUCTO_CONCEPTO,DES_PRODUCTO_CONCEPTO,COD_PRODUCTO_PAQUETE,DES_PRODUCTO_PAQUETE,"
                            + " COD_PRODUCTO_RP,TECNOLOGIA,PORCENTAJE,IMPORTE,PRODUCTO_FIN,"
                            + " IMPORTE_FIN,TIPO_IVA,CUOTA_IVA,CUENTA_BALANCE,CONCEPTO_CONTABLE, "
                            + " CUENTA,CODIGO_EMPRESA_GRUPO,CONTABILIDAD_PRODUCTO, TIPO_CONTRATO_CONVERGENTE,TIPO_CONTRATO) "
                            + " values (?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?, ?,?,?,?,?)");
            while (rs.next()) {
                for (int i = 1; i < 31; i++)
                    p5ins.setObject(i, rs.getObject(i));
                p5ins.executeUpdate();
            }
            rs.close();

            PreparedStatement p6 = connTab.prepareStatement("SELECT P5.CODIGO_SOCIEDAD AS  CODIGO_SOCIEDAD, " //
                    + "    P5.FECHA_DOCUMENTO AS FECHA_DOCUMENTO, " //
                    + "    P5.FECHA_REGISTRO_CONTABLE AS FECHA_REGISTRO_CONTABLE, "//
                    + "    P5.SECCION_TIPO_OPERACION AS SECCION_TIPO_OPERACION, " //
                    + "    P5.TIPO_MOVIMIENTO AS TIPO_MOVIMIENTO,"// 5
                    + "    P5.CENTRO_COSTE AS CENTRO_COSTE, " //
                    + "    P5.CANAL AS CANAL, " //
                    + "    P5.TXT_CAT_CLIENTE AS SEGMENTO, " //
                    + " SELECT" //
                    + "    P5.CODIGO_SOCIEDAD AS  CODIGO_SOCIEDAD, " //
                    + "    P5.FECHA_DOCUMENTO AS FECHA_DOCUMENTO, " // 10
                    + "    P5.FECHA_REGISTRO_CONTABLE AS FECHA_REGISTRO_CONTABLE, " //
                    + "    P5.SECCION_TIPO_OPERACION AS SECCION_TIPO_OPERACION, "//
                    + "    P5.TIPO_MOVIMIENTO AS TIPO_MOVIMIENTO," //
                    + "    P5.CENTRO_COSTE AS CENTRO_COSTE, " //
                    + "    P5.CANAL AS CANAL, "// 15
                    + "    P5.TXT_CAT_CLIENTE AS SEGMENTO, " //
                    + "    P5.CUENTA AS CUENTA,"//
                    + "    CASE WHEN P5.TIPO_CONTRATO_CONVERGENTE IS NOT NULL AND P5.PRODUCTO_FIN='LLAMADAS' THEN TIPO_CONTRATO_CONVERGENTE ELSE P5.TIPO_CONTRATO END AS TIPO_CONTRATO,"
                    + "   '100' as OPERADOR," //
                    + "   '01' as MARCA," // 20
                    + "    P5.CUENTA_BALANCE AS CUENTA_BALANCE,"//
                    + "    P5.CODIGO_EMPRESA_GRUPO AS CODIGO_EMPRESA_GRUPO," //
                    + "    CASE WHEN P5.TIPO_IVA = '21' THEN 'IVA' ELSE '' END AS TIPO_IVA," //
                    + "    SUM(P5.CUOTA_IVA) AS CUOTA_IVA,"//
                    + "   sum(case when P5.CUOTA_IVA is null then (P5.IMPORTE_FIN) else (P5.IMPORTE_FIN)+(P5.CUOTA_IVA) end) AS IMPORTE_TOTAL,"// 25
                    + "    SUM(P5.IMPORTE_FIN)  AS BASE_IMPONIBLE," //
                    + "    P5.CONTABILIDAD_PRODUCTO AS COD_PRODUCTO" //
                    + " FROM TABGOSSAN.P5_INT_FAC_NAV P5"
                    + " where P5.CONCEPTO_CONTABLE NOT LIKE 'IVA' AND (P5.IMPORTE NOT LIKE 0 OR  P5.IMPORTE NOT LIKE NULL) " //
                    + " GROUP BY " + "    P5.CODIGO_SOCIEDAD, " //
                    + "    P5.FECHA_DOCUMENTO, " //
                    + "    P5.FECHA_REGISTRO_CONTABLE, " //
                    + "    P5.SECCION_TIPO_OPERACION, "//
                    + "    P5.TIPO_MOVIMIENTO," //
                    + "    P5.CENTRO_COSTE," //
                    + "    P5.CANAL," //
                    + "    P5.TXT_CAT_CLIENTE," //
                    + "    P5.CUENTA,"//
                    + "    P5.COD_PRODUCTO_RP ," //
                    + "    P5.PRODUCTO_FIN," //
                    + "    P5.TIPO_CONTRATO," //
                    + "    P5.TIPO_CONTRATO_CONVERGENTE," //
                    + "   '01'," //
                    + "   '01' ," //
                    + "    P5.CUENTA_BALANCE ," //
                    + "    P5.CODIGO_EMPRESA_GRUPO," //
                    + "    P5.TIPO_IVA ," //
                    + "    P5.CONTABILIDAD_PRODUCTO");

            // Comercial
            rs = p6.executeQuery();
            PrintWriter writer = new PrintWriter("criterio");

            while (rs.next()) {
                for (int i = 1; i < 28; i++)
                    writer.print(rs.getString(i) + ";"); // defineir separador
                writer.println();

            }
            writer.flush();
            rs.close();

            int iCont = 0;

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
