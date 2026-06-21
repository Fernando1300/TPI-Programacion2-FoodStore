package integrado.prog2.config;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.w3c.dom.Element;

public class ConexionDB {
    private static String url;
    private static String user;
    private static String password;
    private static String driver;

    static {
        try {
            // 1. Forzar la carga manual del archivo .jar que pegaste en la raíz del proyecto
            File jarFile = new File("mysql-connector-j-9.7.0.jar");
            if (jarFile.exists()) {
                URL[] urls = { jarFile.toURI().toURL() };
                URLClassLoader child = new URLClassLoader(urls, ConexionDB.class.getClassLoader());
                // Esto registra el driver directamente en el entorno de ejecución saltándose a IntelliJ
                Class.forName("com.mysql.cj.jdbc.Driver", true, child);
            }
        } catch (Exception e) {
            System.err.println("Aviso: No se pudo inyectar el JAR localmente, se intentará carga estándar.");
        }

        try (InputStream is = ConexionDB.class.getClassLoader().getResourceAsStream("persistence.xml")) {
            if (is == null) {
                throw new RuntimeException("No se pudo encontrar el archivo persistence.xml en resources.");
            }

            DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
            Document doc = dBuilder.parse(is);
            doc.getDocumentElement().normalize();

            NodeList nList = doc.getElementsByTagName("property");
            for (int i = 0; i < nList.getLength(); i++) {
                Element element = (Element) nList.item(i);
                String name = element.getAttribute("name");
                String value = element.getAttribute("value");

                switch (name) {
                    case "jakarta.persistence.jdbc.url" -> url = value;
                    case "jakarta.persistence.jdbc.user" -> user = value;
                    case "jakarta.persistence.jdbc.password" -> password = value;
                    case "jakarta.persistence.jdbc.driver" -> driver = value;
                }
            }

            // 2. Intentar registrar de forma global por si las dudas
            try {
                Class.forName(driver);
            } catch (ClassNotFoundException e) {
                // Si el cargador estándar falla, intentamos usar el Driver genérico directo
                DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
            }

        } catch (Exception e) {
            System.err.println("Error crítico al cargar la configuración de la base de datos: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Connection getConexion() throws SQLException {
        if (url == null || user == null) {
            throw new SQLException("La configuración de la base de datos no se cargó correctamente.");
        }
        return DriverManager.getConnection(url, user, password);
    }
}