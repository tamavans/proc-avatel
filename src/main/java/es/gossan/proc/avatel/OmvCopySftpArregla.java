package es.gossan.proc.avatel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.zip.GZIPOutputStream;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;

public class OmvCopySftpArregla {

    public static void main(String args[]) throws Exception {

        OmvCopySftpArregla oFtpCdrs = new OmvCopySftpArregla();
        try {
            oFtpCdrs.main2(args);
        } catch (ArrayIndexOutOfBoundsException a) {

        }
    }

    public void main2(String[] args) {
        // String sUser = args[0];
        // String sPasswd = args[1];
        // String sDataBase = args[2];

        Session session = null;
        ChannelSftp sftpChannel = null;

        try {

            // Connection connO;

            DateFormat dfAvatel = new SimpleDateFormat("yyyyMMdd_hhmmss");

            JSch jsch = new JSch();

            session = jsch.getSession("gossan_omv", "10.45.100.115", 22);
            session.setPassword("0lNnSl50poD23pVRFYM");
            session.setConfig("StrictHostKeyChecking", "no");
            System.out.println("Establishing Connection...");
            try {
                session.connect();
            } catch (com.jcraft.jsch.JSchException aa) {
                aa.printStackTrace();
                session.disconnect();
                return;
            }
            System.out.println("Connection established.");
            System.out.println("Crating SFTP Channel.");
            sftpChannel = (ChannelSftp) session.openChannel("sftp");
            sftpChannel.connect();

            System.out.println("Connected");

            Date now = new Date();
            String sRuta = "/DATA/gossan/RA/temp/11/";
            File f = new File(sRuta);
            File[] f2 = f.listFiles();
            for (File ficheros : f2) {

                if (ficheros.getName().startsWith("CDR")) {
                    int ii = ficheros.getName().substring(4).indexOf("_");
                    System.out.println(ficheros.getName() + " " + ii + " " + ficheros.getName().substring(4));
                    String SinCdr = ficheros.getName().substring(4);
                    String sCodCliente = SinCdr.substring(0, ii);
                    System.out.println("Name " + ficheros.getName() + " " + sCodCliente);

                    Path source = Paths.get("/DATA/gossan/RA/temp/11/" + ficheros.getName());

                    // String sFile = "CDR_" + ficheros.getName().substring(1) + "_" + dfAvatel.format(now) + ".csv";

                    Path target = Paths.get("/DATA/gossan/RA/temp/11/33/" + ficheros.getName() + ".gz");

                    compressGzip(source, target);
                    // Desbloquear

                    procesarFichero(target.toFile(), ficheros.getName(), sftpChannel, sCodCliente);

                }
            }
            sftpChannel.disconnect();
            session.disconnect();

        } catch (JSchException | IOException | SftpException sq) {
            sq.printStackTrace();
            sftpChannel.disconnect();
            session.disconnect();
        }

    }

    private void compressGzip(Path source, Path target) throws FileNotFoundException, IOException {
        // TODO Auto-generated method stub
        // System.out.println(source.toString() + " " + target.toString());
        try (GZIPOutputStream gos = new GZIPOutputStream(new FileOutputStream(target.toFile()));
                FileInputStream fis = new FileInputStream(source.toFile())) {

            // copy file
            byte[] buffer = new byte[1024];
            int len;
            while ((len = fis.read(buffer)) > 0) {
                gos.write(buffer, 0, len);
            }

        }
    }

    private void procesarFichero(File fichero, String sFileName, ChannelSftp sftp, String sCodCliente) throws IOException, SftpException {
        // TODO Auto-generated method stub

        String sFichero = fichero.getAbsolutePath();
        File file = new File(sFichero);
        InputStream ins = new FileInputStream(file);

        sftp.cd("/operador_cdr_" + sCodCliente + "/Pendientes_Tarificacion");

        System.out.println("Copia " + file.getName());
        sftp.put(ins, new String(file.getName().getBytes(), "UTF-8"));

        sftp.cd("/Backup/operador_cdr_" + sCodCliente);

        File fileBackup;

        fileBackup = new File("T" + sFichero);

        ins = new FileInputStream(file);
        sftp.put(ins, new String(fileBackup.getName().getBytes(), "UTF-8"));

    }

}
