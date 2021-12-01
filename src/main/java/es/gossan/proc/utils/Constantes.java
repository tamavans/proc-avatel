package es.gossan.proc.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;

public class Constantes {

    public Constantes() {
        // TODO Auto-generated constructor stub
    }

    static Map<String, Map<String, String>> cacheBuffer;

    public static int iNumPaginasImp = 0;

    static {
        cacheBuffer = new HashMap<String, Map<String, String>>();
    }

    public synchronized static String getPropiedad(Connection conn, String sclave, String sDefault) {
        String vValue;

        vValue = getPropiedad(conn, sclave);

        if (vValue == null) {
            vValue = sDefault;
        }

        return vValue;
    }

    public synchronized static String getPropiedad(Connection conn, String sclave) {
        Map<String, String> cache = null;
        try {
            String username = conn.getMetaData().getUserName();
            cache = cacheBuffer.get(username);
            if (cache == null) {
                cache = new HashMap<String, String>();
                cacheBuffer.put(username, cache);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        if (cache != null) {
            if (cache.isEmpty()) {
                PreparedStatement pstmt = null;
                ResultSet rs = null;
                try {
                    pstmt = conn.prepareStatement("select * from gs_param");
                    rs = pstmt.executeQuery();
                    while (rs.next()) {
                        cache.put(rs.getString("ID"), rs.getString("VALUE"));
                    }
                } catch (SQLException sq) {
                    sq.printStackTrace();
                } finally {
                    try {
                        if (rs != null && !rs.isClosed()) {
                            rs.close();
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                    try {
                        if (pstmt != null && !pstmt.isClosed()) {
                            pstmt.close();
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
                return cache.get(sclave);
            } else {
                if (cache.containsKey(sclave)) {
                    return cache.get(sclave);
                } else {
                    String valor = null;
                    PreparedStatement pstmt = null;
                    ResultSet rs = null;
                    try {

                        pstmt = conn.prepareStatement("select VALUE from gs_param where ID= ? ");
                        pstmt.setString(1, sclave);
                        rs = pstmt.executeQuery();
                        if (rs.next()) {
                            valor = rs.getString("VALUE");
                            cache.put(sclave, valor);
                        } else {
                            cache.put(sclave, null);
                        }
                    } catch (SQLException sq) {
                        sq.printStackTrace();
                    } finally {
                        try {
                            if (rs != null && !rs.isClosed()) {
                                rs.close();
                            }
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                        try {
                            if (pstmt != null && !pstmt.isClosed()) {
                                pstmt.close();
                            }
                        } catch (SQLException e) {
                            e.printStackTrace();
                        }
                    }
                    return valor;
                }
            }
        }
        return null;
    }

    public static synchronized void refresh(Connection conn) {

        String valor = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            Map<String, String> cache = new HashMap<String, String>();
            cacheBuffer.put(conn.getMetaData().getUserName(), cache);

            pstmt = conn.prepareStatement("select ID, VALUE from gs_param ");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                valor = rs.getString("VALUE");
                cache.put(rs.getString("ID"), valor);
            }
        } catch (SQLException sq) {
            sq.printStackTrace();
        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            if (pstmt != null) {
                try {
                    pstmt.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static synchronized String Esquema(Connection conn) {
        String esquema = null;

        PreparedStatement pstmt = null;
        ResultSet rs = null;
        try {
            pstmt = conn.prepareStatement("select user from dual");
            rs = pstmt.executeQuery();
            while (rs.next()) {
                esquema = rs.getString("user");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            try {
                if (rs != null && !rs.isClosed()) {
                    rs.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (pstmt != null && !pstmt.isClosed()) {
                    pstmt.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        if (esquema == null || esquema.trim().length() <= 0) {
            return "BILLING";
        } else {
            return esquema;
        }
    }

    /**
     * El ID del parámetro en GS_PARAM podrá estár formado por el nombre del parámetro y seguido por:
     * 
     * _SERIE + codSerie
     * 
     * _TIPDOCUM + codTipDocum
     * 
     * _CATCLIENTE + codCadCliente
     * 
     * # + fecha en formado yyyymmdd
     * 
     * 
     * Ejemplos:
     * 
     * IMPRESION_LOGO_FACTURA_TIPDOCUM2
     * 
     * IMPRESION_LOGO_FACTURA_TIPDOCUM2_SERIE1
     * 
     * IMPRESION_LOGO_FACTURA#20200201
     * 
     * IMPRESION_LOGO_FACTURA_CATCLIENTE1#20200201
     * 
     * IMPRESION_LOGO_FACTURA#20200201_SERIE25
     */
    public static synchronized String getPropiedadParemetrico(Connection conn, String sclave, //
            Long facturaSerie, //
            Long facturaTipDocum, //
            Date fecha, //
            Long catCliente) {

        String vSql;
        String[] vValues = { null, null, null, null, null };
        String vValue = null;
        int vPrioridad;
        boolean vIsValid;
        Pattern pattern = null;
        Matcher matcher = null;

        vSql = "SELECT * FROM GS_PARAM WHERE ID LIKE ?";

        try (PreparedStatement vPs = conn.prepareStatement(vSql)) {

            vPs.setString(1, sclave + "%");

            try (ResultSet vRs = vPs.executeQuery()) {

                while (vRs.next()) {
                    vPrioridad = 0;

                    // Verifico que el parametro obtenido corresponde a la clave solicitada
                    int indexSerie = vRs.getString("ID").indexOf("_SERIE");
                    int indexTipDocum = vRs.getString("ID").indexOf("_TIPDOCUM");
                    int indexFecha = vRs.getString("ID").indexOf("#");
                    int indexCatCliente = vRs.getString("ID").indexOf("_CATCLIENTE");

                    int indexMenor = 9999;

                    if (indexSerie > -1 && indexSerie < indexMenor)
                        indexMenor = indexSerie;

                    if (indexTipDocum > -1 && indexTipDocum < indexMenor)
                        indexMenor = indexTipDocum;

                    if (indexFecha > -1 && indexFecha < indexMenor)
                        indexMenor = indexFecha;

                    if (indexCatCliente > -1 && indexCatCliente < indexMenor)
                        indexMenor = indexCatCliente;

                    if (indexMenor > -1 && indexMenor < 9999)
                        vIsValid = vRs.getString("ID").substring(0, indexMenor).equals(sclave);
                    else
                        vIsValid = vRs.getString("ID").equals(sclave);

                    // Comienzo las validaciones de cada parámetro
                    if (vIsValid && indexSerie > -1) {
                        pattern = Pattern.compile(".+_SERIE(\\d+).*");
                        matcher = pattern.matcher(vRs.getString("ID"));

                        if (facturaSerie != null //
                                && facturaSerie != 0 //
                                && matcher.matches()//
                                && matcher.group(1).equals(facturaSerie.toString())) {
                            vPrioridad++;
                        } else {
                            vIsValid = false;
                        }
                    }

                    if (vIsValid && indexTipDocum > -1) {
                        pattern = Pattern.compile(".+_TIPDOCUM(\\d+).*");
                        matcher = pattern.matcher(vRs.getString("ID"));

                        if (facturaTipDocum != null //
                                && facturaTipDocum != 0 //
                                && matcher.matches() //
                                && matcher.group(1).equals(facturaTipDocum.toString())) {
                            vPrioridad++;
                        } else {
                            vIsValid = false;
                        }
                    }

                    if (vIsValid && indexFecha > -1) {
                        SimpleDateFormat vSdf = new SimpleDateFormat("yyyyMMdd");

                        pattern = Pattern.compile(".+#(\\d+).*");
                        matcher = pattern.matcher(vRs.getString("ID"));

                        if (matcher.matches()) {
                            Date vFecha = vSdf.parse(matcher.group(1));
                            Date vFechaEmision = fecha;

                            if (fecha != null && vFecha.compareTo(vFechaEmision) <= 0) {
                                vPrioridad++;
                            } else {
                                vIsValid = false;
                            }
                        } else {
                            vIsValid = false;
                        }
                    }

                    if (vIsValid && indexCatCliente > -1) {
                        pattern = Pattern.compile(".+_CATCLIENTE(\\d+).*");
                        matcher = pattern.matcher(vRs.getString("ID"));

                        if (catCliente != null //
                                && catCliente != 0 //
                                && matcher.matches() //
                                && matcher.group(1).equals(catCliente.toString())) {
                            vPrioridad++;
                        } else {
                            vIsValid = false;
                        }
                    }

                    if (vIsValid) {
                        vValues[vPrioridad] = vValue = vRs.getString("VALUE");
                    }
                }
            }
        } catch (SQLException | ParseException e) {
            e.printStackTrace();
        }

        for (int i = vValues.length - 1; i >= 0; i--) {
            if (StringUtils.isNotBlank(vValues[i])) {
                vValue = vValues[i];
                break;
            }
        }

        return vValue;
    }
}
