package es.gossan.proc.avatel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class OmvCompare {

    public static void main(String args[]) throws Exception {

        OmvCompare oFtpCdrs = new OmvCompare();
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

            connP = DriverManager.getConnection("jdbc:postgresql://10.250.10.156:5432/cdr_pro", "cdr_pro", "CDR_PRO");
            connP.setAutoCommit(true);
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());

            connO = DriverManager.getConnection("jdbc:oracle:thin:omv_own/OMV_OWN@OMV?TNS_ADMIN=/home/gossan/resources/config");
            connO.setAutoCommit(true);

            PreparedStatement pstOCS = connP.prepareStatement(
                    "SELECT * FROM cdr_own_pro.cdr_tb_mediacion_ocs where b_fechainicio >= '2021-07-24 00:00' and b_fechainicio < '2021-07-25 00:00' and b_tipollamada like '%Voice%' ");

            //// ORACLE

            PreparedStatement pstGetLlamadas = connO.prepareStatement("select * from ra_llamada where B_UNIQUERECORDIDENTIFIER=?");
            PreparedStatement pstGetCongelad = connO.prepareStatement("select * from ra_llamada_congeladas where B_UNIQUERECORDIDENTIFIER=?");

            ResultSet rs = pstOCS.executeQuery();

            int i = 0;
            int j = 0;
            while (rs.next()) {
                String B_UNIQUERECORDIDENTIFIER = rs.getString("B_UNIQUERECORDIDENTIFIER");
                pstGetLlamadas.setString(1, B_UNIQUERECORDIDENTIFIER);
                // System.out.println(B_UNIQUERECORDIDENTIFIER);
                i++;
                ResultSet rsL = pstGetLlamadas.executeQuery();
                if (!rsL.next()) {
                    pstGetCongelad.setString(1, B_UNIQUERECORDIDENTIFIER);
                    j++;
                    ResultSet rsC = pstGetCongelad.executeQuery();
                    // System.out.println(B_UNIQUERECORDIDENTIFIER);
                    if (!rsC.next()) {
                        System.out.println(B_UNIQUERECORDIDENTIFIER);
                    }
                    rsC.close();
                }
                rsL.close();

            }
            System.out.println(i + " " + j);
            rs.close();

            // connP.rollback();
        } catch (SQLException | ClassNotFoundException sq) {
            sq.printStackTrace();
        }

    }

}
