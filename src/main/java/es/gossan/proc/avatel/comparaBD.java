package es.gossan.proc.avatel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class comparaBD {

    public void main2(String[] args) {
        // String sUser = args[0];
        // String sPasswd = args[1];
        // String sDataBase = args[2];
        try {
            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
            Connection conn;

            conn = DriverManager.getConnection(args[0]);

            conn.setAutoCommit(true);

            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());
            Connection conn2;
            conn2 = DriverManager.getConnection(args[1]);

            PreparedStatement ps = conn.prepareStatement("delete  clis");

            ps.executeUpdate();

            ps = conn.prepareStatement("insert into clis select distinct cod_cliente from cc_clientes where cod_cliente_p = " + args[2]);

            ps.executeUpdate();

            ps = conn.prepareStatement(
                    "select B_UNIQUERECORDIDENTIFIER from ra_llamada where cod_periodo=10821 and cod_cliente in (select cod from clis) ");

            int i = 0;
            int j = 0;
            ResultSet rs = ps.executeQuery();
            PreparedStatement ps2 = conn2.prepareStatement("select * from ra_llamada where B_UNIQUERECORDIDENTIFIER=?");
            PreparedStatement ps3 = conn2.prepareStatement("select * from ra_llamada_CONGELADAS where B_UNIQUERECORDIDENTIFIER=?");
            while (rs.next()) {
                i++;
                ps2.setString(1, rs.getString(1));
                ResultSet rs2 = ps2.executeQuery();
                if (rs2.next() == false) {
                    ps3.setString(1, rs.getString(1));
                    ResultSet rs3 = ps3.executeQuery();
                    if (rs3.next() == false) {
                        System.err.println(rs.getString(1));
                        j++;
                    }
                    rs3.close();
                }
                rs2.close();
                double result = i % 10000;
                if (result == 0)
                    System.out.println(i);

            }
            rs.close();
            System.out.println("Total " + j);

        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

    }

    public static void main(String args[]) throws Exception {

        comparaBD oFtpCdrs = new comparaBD();
        try {
            oFtpCdrs.main2(args);
        } catch (ArrayIndexOutOfBoundsException a) {

        }
    }

}
