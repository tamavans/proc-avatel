package es.gossan.proc.avatel;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TreeMap;
import java.util.zip.GZIPInputStream;

public class OmvPreCopySftp_comprueba2 {

    public static void main(String args[]) throws Exception {

        OmvPreCopySftp_comprueba2 oFtpCdrs = new OmvPreCopySftp_comprueba2();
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
            String sRuta = "/DATA/gossan/RA/temp/";
            File f = new File(sRuta);
            File[] f2 = f.listFiles();

            for (File ficheros : f2) {
                // Print the names of files and directories
                // if (fich.isDirectory())

                // File[] fCli = fich.listFiles();
                // for (File ficheros : fCli)

                // System.out.println("Name " + ficheros.getName());
                if (ficheros.getName().startsWith("CDR")) {
                    File oFichero = new File("/DATA/gossan/RA/temp/" + ficheros.getName());

                    FileInputStream fis = new FileInputStream(oFichero);
                    GZIPInputStream gzis = new GZIPInputStream(fis);
                    InputStreamReader reader2 = new InputStreamReader(gzis);
                    BufferedReader brStdIn = new BufferedReader(reader2);
                    // ajara
                    String s;
                    int iI = 0;
                    TreeMap<String, String> set = new TreeMap<String, String>();
                    while ((s = brStdIn.readLine()) != null) {

                        String[] sS = s.split(",");
                        String oR = set.put(sS[9], s);

                        if (oR != null && ficheros.getName().contains("202107")) {
                            iI = 1;
                        }
                    }
                    if (iI == 1) {
                        System.out.println("Name " + ficheros.getName());
                        FileWriter fileWriter = new FileWriter(
                                "/DATA/gossan/RA/temp/11/" + ficheros.getName().substring(0, ficheros.getName().length() - 3), true);
                        for (String treeKey : set.keySet()) {
                            fileWriter.write(set.get(treeKey) + System.lineSeparator());
                        }
                        fileWriter.close();
                    }

                }
            }

        } catch (IOException sq) {
            sq.printStackTrace();

        }

    }

}
