import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;
import java.util.*;

public class Servidor {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        server.createContext("/", peti -> {
            String met = peti.getRequestMethod();
            String ruta = peti.getRequestURI().getPath();

            try {
                if (met.equals("GET")) {
                    if (ruta.endsWith(".mp4")) {
                        File vid = new File(ruta.substring(1));
                        if (vid.exists()) {
                            peti.getResponseHeaders().set("Content-Type", "video/mp4");
                            peti.sendResponseHeaders(200, vid.length());
                            try (OutputStream out = peti.getResponseBody(); FileInputStream in = new FileInputStream(vid)) {
                                byte[] buf = new byte[8192]; 
                                int leidos;
                                while ((leidos = in.read(buf)) != -1) {
                                    out.write(buf, 0, leidos);
                                }
                            }
                            return;
                        }
                    }

                    if (ruta.equals("/")) {
                        peti.getResponseHeaders().add("Set-Cookie", "rol=; Path=/; Max-Age=0");
                        enviar(peti, new String(Files.readAllBytes(Paths.get("login.html")), "UTF-8"));
                        return;
                    }

                    String rol = obtRol(peti.getRequestHeaders().getFirst("Cookie"));
                    if (rol == null) {
                        irA(peti, "/");
                        return;
                    }

                    if ((ruta.equals("/almacen") || ruta.equals("/empleados")) && !rol.equals("ADMIN")) {
                        enviar(peti, "<h1 style='color:red; text-align:center; margin-top:100px;'>ACCESO DENEGADO</h1>");
                        return;
                    }

                    String archHtml = ruta.substring(1) + ".html";
                    if (!Files.exists(Paths.get(archHtml))) {
                        enviar(peti, "Error: No se encontro " + archHtml);
                        return;
                    }
                    String web = new String(Files.readAllBytes(Paths.get(archHtml)), "UTF-8");

                    if (ruta.equals("/almacen") || ruta.equals("/ventas")) {
                        crearArch("datos.txt", "");
                        StringBuilder tabla = new StringBuilder();
                        List<String> lins = Files.readAllLines(Paths.get("datos.txt"));
                        Collections.reverse(lins);
                        
                        for (String lin : lins) {
                            String[] parts = lin.split(",");
                            if (parts.length >= 3) {
                                String prec = parts.length >= 4 ? parts[3] : "0.00";
                                tabla.append("<tr><td><b>").append(parts[0]).append("</b></td><td>").append(parts[1])
                                     .append("</td><td><span class='badge bg-success'>").append(parts[2]).append("</span></td>");
                                if (ruta.equals("/almacen")) {
                                    tabla.append("<td>S/ ").append(prec).append("</td><td><form action='/eliminar' method='POST' style='margin:0;'><input type='hidden' name='id' value='")
                                         .append(parts[0]).append("'><button class='btn btn-danger btn-sm'>X</button></form></td>");
                                }
                                tabla.append("</tr>");
                            }
                        }
                        web = web.replace("[INSERTE_DATOS_AQUI]", tabla.toString());
                        
                        if (ruta.equals("/ventas")) {
                            StringBuilder bol = new StringBuilder();
                            double tot = 0.0;
                            if (Files.exists(Paths.get("boleta_reciente.txt"))) {
                                for (String itm : Files.readAllLines(Paths.get("boleta_reciente.txt"))) {
                                    String[] parts = itm.split(",");
                                    if (parts.length >= 5) {
                                        bol.append("<tr><td>").append(parts[0]).append("</td><td>").append(parts[1])
                                              .append("</td><td>S/ ").append(parts[2]).append("</td><td><b>S/ ").append(parts[3])
                                              .append("</b></td><td class='text-muted small'>").append(parts[4]).append("</td></tr>");
                                        tot += Double.parseDouble(parts[3]);
                                    }
                                }
                            }
                            bol.append("<tr class='table-success'><td colspan='3' class='text-end fw-bold'>TOTAL:</td><td colspan='2' class='fw-bold text-primary'>S/ ")
                                  .append(String.format(Locale.US, "%.2f", tot)).append("</td></tr>");
                            web = web.replace("[INSERTE_BOLETA_AQUI]", bol.toString());
                        }
                    }

                    if (ruta.equals("/empleados")) {
                        crearArch("tarjetas.txt", "ADMIN123,Admin Principal,ADMIN\nCAJA123,ARNY,EMPLEADO\n");
                        StringBuilder tabEmp = new StringBuilder();
                        for (String tarj : Files.readAllLines(Paths.get("tarjetas.txt"))) {
                            String[] parts = tarj.split(",");
                            if (parts.length >= 3) {
                                tabEmp.append("<tr><td><b>").append(parts[0]).append("</b></td><td>").append(parts[1])
                                      .append("</td><td><span class='badge ").append(parts[2].equals("ADMIN") ? "bg-danger" : "bg-info")
                                      .append("'>").append(parts[2]).append("</span></td><td><form action='/eliminar_empleado' method='POST' style='margin:0;'><input type='hidden' name='id' value='")
                                      .append(parts[0]).append("'><button class='btn btn-outline-danger btn-sm'>X</button></form></td></tr>");
                            }
                        }
                        web = web.replace("[INSERTE_EMPLEADOS_AQUI]", tabEmp.toString());
                    }

                    enviar(peti, web);

                } else if (met.equals("POST")) {
                    String cuerpo = new BufferedReader(new InputStreamReader(peti.getRequestBody(), "UTF-8")).readLine();
                    Map<String, String> form = leerForm(cuerpo == null ? "" : cuerpo);

                    if (ruta.equals("/login")) {
                        crearArch("tarjetas.txt", "ADMIN123,Admin Principal,ADMIN\nCAJA123,ARNY,EMPLEADO\n");
                        String idIng = form.get("id").trim();
                        String rolEnc = null;
                        for (String tarj : Files.readAllLines(Paths.get("tarjetas.txt"))) {
                            String[] parts = tarj.split(",");
                            if (parts.length >= 3 && parts[0].trim().equals(idIng)) {
                                rolEnc = parts[2].trim();
                                break;
                            }
                        }
                        if (rolEnc != null) {
                            peti.getResponseHeaders().add("Set-Cookie", "rol=" + rolEnc + "; Path=/; HttpOnly");
                            irA(peti, rolEnc.equals("ADMIN") ? "/almacen" : "/ventas");
                        } else {
                            irA(peti, "/");
                        }
                    } else if (ruta.equals("/agregar")) {
                        String nuevoProd = form.get("id") + "," + form.get("nombre") + "," + form.get("stock") + "," + form.getOrDefault("precio", "0.00") + "\n";
                        Files.write(Paths.get("datos.txt"), nuevoProd.getBytes("UTF-8"), StandardOpenOption.APPEND, StandardOpenOption.CREATE);
                        irA(peti, "/almacen");
                    } else if (ruta.equals("/eliminar")) {
                        borrarLin("datos.txt", form.get("id"));
                        irA(peti, "/almacen");
                    } else if (ruta.equals("/agregar_empleado")) {
                        String nuevoEmp = form.get("id").trim() + "," + form.get("nombre") + "," + form.get("rol") + "\n";
                        Files.write(Paths.get("tarjetas.txt"), nuevoEmp.getBytes("UTF-8"), StandardOpenOption.APPEND, StandardOpenOption.CREATE);
                        irA(peti, "/empleados");
                    } else if (ruta.equals("/eliminar_empleado")) {
                        borrarLin("tarjetas.txt", form.get("id"));
                        irA(peti, "/empleados");
                    } else if (ruta.equals("/vender")) {
                        String idVta = form.get("id");
                        int cant = Integer.parseInt(form.getOrDefault("cantidad", "1"));
                        List<String> inv = Files.readAllLines(Paths.get("datos.txt"));
                        List<String> invAct = new ArrayList<>();
                        String nomProd = "Desconocido";
                        double precProd = 0.0;
                        boolean prodEnc = false;

                        for (String lin : inv) {
                            String[] parts = lin.split(",");
                            if (parts.length >= 4) {
                                if (parts[0].trim().equals(idVta)) {
                                    nomProd = parts[1].trim();
                                    precProd = Double.parseDouble(parts[3].trim());
                                    int stockRest = Math.max(0, Integer.parseInt(parts[2].trim()) - cant);
                                    invAct.add(parts[0] + "," + parts[1] + "," + stockRest + "," + parts[3]);
                                    prodEnc = true;
                                } else {
                                    invAct.add(lin);
                                }
                            }
                        }
                        if (prodEnc) {
                            Files.write(Paths.get("datos.txt"), invAct);
                            String regBol = cant + "," + nomProd + "," + precProd + "," + (cant * precProd) + "," + idVta + "\n";
                            Files.write(Paths.get("boleta_reciente.txt"), regBol.getBytes("UTF-8"), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                        }
                        irA(peti, "/ventas");
                    } else if (ruta.equals("/finalizar_venta")) {
                        Path rutaBol = Paths.get("boleta_reciente.txt");
                        if (Files.exists(rutaBol)) {
                            Files.write(Paths.get("historial_ventas.txt"), ("\n--- VENTA: " + java.time.LocalDateTime.now() + " ---\n").getBytes("UTF-8"), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
                            Files.write(Paths.get("historial_ventas.txt"), Files.readAllBytes(rutaBol), StandardOpenOption.APPEND);
                            Files.delete(rutaBol); 
                        }
                        irA(peti, "/ventas");
                    }
                }
            } catch (Exception e) {
                enviar(peti, "<h1>Error</h1><p>" + e.getMessage() + "</p>");
            }
        });
        server.start();
        System.out.println("Servidor iniciado correctamente en http://localhost:8080");
    }

    private static void crearArch(String nom, String cont) throws IOException { 
        if (!Files.exists(Paths.get(nom))) {
            Files.write(Paths.get(nom), cont.getBytes("UTF-8")); 
        }
    }
    
    private static void borrarLin(String arch, String idBorrar) throws IOException {
        List<String> linsQuedan = new ArrayList<>();
        for (String lin : Files.readAllLines(Paths.get(arch))) {
            if (!lin.startsWith(idBorrar + ",")) linsQuedan.add(lin);
        }
        Files.write(Paths.get(arch), linsQuedan);
    }
    
    private static String obtRol(String cks) {
        if (cks != null) {
            for (String ck : cks.split(";")) {
                if (ck.trim().startsWith("rol=")) return ck.trim().substring(4);
            }
        }
        return null;
    }
    
    private static void irA(HttpExchange peti, String dest) throws IOException { 
        peti.getResponseHeaders().set("Location", dest); 
        peti.sendResponseHeaders(303, -1); 
        peti.close(); 
    }
    
    private static void enviar(HttpExchange peti, String html) throws IOException {
        byte[] b = html.getBytes("UTF-8");
        peti.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        peti.sendResponseHeaders(200, b.length);
        try (OutputStream out = peti.getResponseBody()) { out.write(b); }
    }
    
    private static Map<String, String> leerForm(String dForm) {
        Map<String, String> vals = new HashMap<>();
        for (String param : dForm.split("&")) {
            String[] cv = param.split("=");
            if (cv.length > 1) {
                try { vals.put(cv[0], java.net.URLDecoder.decode(cv[1], "UTF-8").replace("+", " ")); } catch (Exception e) {}
            }
        }
        return vals;
    }
}