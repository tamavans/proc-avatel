package es.gossan.proc.avatel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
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

public class OmvCopySftp {

    public static void main(String args[]) throws Exception {

        OmvCopySftp oFtpCdrs = new OmvCopySftp();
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

            DateFormat dfAvatel = new SimpleDateFormat("yyyyMMdd_HHmmss");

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
            String sRuta = "/DATA/gossan/RA/";
            File f = new File(sRuta);
            File[] f2 = f.listFiles();
            for (File ficheros : f2) {
                // Print the names of files and directories
                // if (fich.isDirectory())

                // File[] fCli = fich.listFiles();
                // for (File ficheros : fCli)

                //System.out.println("Name " + ficheros.getName());
                if (ficheros.getName().startsWith("T") || ficheros.getName().startsWith("R") || ficheros.getName().startsWith("D")) {
                    // Bloquear
                    try {
                        String sCodCliente = ficheros.getName().substring(1);
                        sftpChannel.cd("/operador_cdr_" + sCodCliente);
                    } catch (SftpException op) {
                        continue;
                    }
                    //System.out.println("Bloqueo " + ficheros.getName());
                    FileChannel channel = new RandomAccessFile(ficheros, "rw").getChannel();
                    FileLock lock = channel.lock();

                    Path source = Paths.get("/DATA/gossan/RA/" + ficheros.getName());

                    String sFile = "CDR_" + ficheros.getName().substring(1) + "_" + dfAvatel.format(now) + ".csv";
                    if (ficheros.getName().startsWith("R")) {
                        sFile = "CDR_RELOAD_" + ficheros.getName().substring(1) + "_" + dfAvatel.format(now) + ".csv";
                    }
                    if (ficheros.getName().startsWith("D")) {
                        sFile = "CDR_UNLOAD_" + ficheros.getName().substring(1) + "_" + dfAvatel.format(now) + ".csv";
                    }
                    Path target = Paths.get("/DATA/gossan/RA/temp/" + sFile + ".gz");


                    compressGzip(source, target);
                    // Desbloquear
                    //System.out.println("Desbloqueo " + ficheros.getName());
                    //Files.delete(source);
                    lock.release();
                    channel.close();
                    try {
                        procesarFichero(target.toFile(), ficheros.getName(), sftpChannel);
                        Files.delete(source);
                    }
                    catch(SftpException op)
                    {
                        System.out.println("Fallo en sftp "+source);
                    }
                }
            }
            sftpChannel.disconnect();
            session.disconnect();

        } catch (IOException | JSchException  sq) {
            sq.printStackTrace();
            sftpChannel.disconnect();
            session.disconnect();
        }

    }

    private void compressGzip(Path source, Path target) throws FileNotFoundException, IOException {
        // TODO Auto-generated method stub
        //System.out.println(source.toString() + " " + target.toString());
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


    private void procesarFichero(File fichero, String sFileName, ChannelSftp sftp) throws IOException, SftpException {
        // TODO Auto-generated method stub

        String sFichero = fichero.getAbsolutePath();
        File file = new File(sFichero);
        InputStream ins = new FileInputStream(file);

        String sCodCliente = sFileName.substring(1);

        if (sFileName.startsWith("T"))
            sftp.cd("/operador_cdr_" + sCodCliente + "/Pendientes_Tarificacion");
        else if (sFileName.startsWith("R"))
            sftp.cd("/operador_cdr_" + sCodCliente + "/Pendientes_Retarificacion");
        else
            sftp.cd("/operador_cdr_" + sCodCliente + "/Pendientes_Destarificacion");

        //System.out.println("Copia " + file.getName());
        sftp.put(ins, new String(file.getName().getBytes(), "UTF-8"));

        sftp.cd("/Backup/operador_cdr_" + sCodCliente);

        File fileBackup;

        if (sFileName.startsWith("T"))
            fileBackup = new File("T" + sFichero);
        else if (sFileName.startsWith("R"))
            fileBackup = new File("R" + sFichero);
        else
            fileBackup = new File("D" + sFichero);

        ins = new FileInputStream(file);
        sftp.put(ins, new String(fileBackup.getName().getBytes(), "UTF-8"));

    }

}
