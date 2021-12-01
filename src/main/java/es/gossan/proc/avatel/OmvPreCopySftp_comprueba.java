package es.gossan.proc.avatel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TreeSet;

public class OmvPreCopySftp_comprueba {

    public static void main(String args[]) throws Exception {

        OmvPreCopySftp_comprueba oFtpCdrs = new OmvPreCopySftp_comprueba();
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

            DateFormat dfAvatel = new SimpleDateFormat("yyyyMMdd_hhmmss");

            System.out.println("Connected");

            Date now = new Date();
            String sRuta = "/DATA/gossan/RA/";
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

                    File oFichero = new File("/DATA/gossan/RA/" + ficheros.getName());
                    InputStreamReader isrStdIn = new InputStreamReader(new FileInputStream(oFichero));
                    BufferedReader brStdIn = new BufferedReader(isrStdIn);
                    String s;
                    while ((s = brStdIn.readLine()) != null) {
                        String[] sS = s.split(",");
                        boolean oR = set.add(sS[9]);
                        if (oR == false) {
                            System.out.println(sS[9]);
                        }
                        // System.out.println("NO" + sS[9]);
                    }

                }
            }

        } catch (IOException sq) {
            sq.printStackTrace();

        }

    }

}
