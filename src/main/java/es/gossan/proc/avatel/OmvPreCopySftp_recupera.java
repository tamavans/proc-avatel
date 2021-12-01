package es.gossan.proc.avatel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TreeSet;

public class OmvPreCopySftp_recupera {

    public static void main(String args[]) throws Exception {

        OmvPreCopySftp_recupera oFtpCdrs = new OmvPreCopySftp_recupera();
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

            // Connection connO;
            Connection connO;

            DriverManager.registerDriver(new oracle.jdbc.driver.OracleDriver());

            // System.setProperty("oracle.net.tns_admin", "/home/gossan/resources/config");

            // connO = DriverManager.getConnection("jdbc:oracle:thin:omv_app/OMV_APP@OMV");
            connO = DriverManager.getConnection("jdbc:oracle:thin:omv_own/OMV_OWN@OMV?TNS_ADMIN=/home/gossan/resources/config");
            connO.setAutoCommit(true);

            PreparedStatement p = connO.prepareStatement("INSERT INTO RA_LLAMADA_EXPORT ( B_UNIQUERECORDIDENTIFIER, IND_OPERACION)  VALUES ( ?,1)");

            DateFormat dfAvatel = new SimpleDateFormat("yyyyMMdd_hhmmss");

            System.out.println("Connected");

            Date now = new Date();
            String sRuta = "/DATA/gossan/RA/11/";
            File f = new File(sRuta);
            File[] f2 = f.listFiles();
            TreeSet<String> set = new TreeSet<String>();
            for (File ficheros : f2) {
                // Print the names of files and directories
                // if (fich.isDirectory())

                // File[] fCli = fich.listFiles();
                // for (File ficheros : fCli)

                System.out.println("Name " + ficheros.getName());
                if (ficheros.getName().startsWith("T") || ficheros.getName().startsWith("R") || ficheros.getName().startsWith("D")) {

                    File oFichero = new File("/DATA/gossan/RA/11/" + ficheros.getName());
                    InputStreamReader isrStdIn = new InputStreamReader(new FileInputStream(oFichero));
                    BufferedReader brStdIn = new BufferedReader(isrStdIn);
                    String s;
                    while ((s = brStdIn.readLine()) != null) {
                        String[] sS = s.split(",");
                        boolean oR = set.add(sS[9]);
                        if (oR == false) {
                            // System.out.println(sS[9]);
                        } else {
                            p.setString(1, sS[9]);
                            p.executeUpdate();
                        }
                        // System.out.println("NO" + sS[9]);
                    }

                }
            }

        } catch (IOException | SQLException sq) {
            sq.printStackTrace();

        }

    }

}
