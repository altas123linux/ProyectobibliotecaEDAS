package com.mycompany.views;


import com.mycompany.biblioteca_digital.modelo.Prestamo;
import com.mycompany.biblioteca_digital.modelo.Libro;
import com.mycompany.biblioteca_digital.modelo.Usuario;
import com.mycompany.biblioteca_digital.modelo.Persona;
import java.time.LocalDate;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;

import java.util.List;

public class vista2 extends javax.swing.JPanel {
    private com.mycompany.biblioteca_digital.servicio.PrestamoControl prestamoDAO;
    private com.mycompany.biblioteca_digital.servicio.LibroOpciones libroDAO;
    private com.mycompany.biblioteca_digital.servicio.RegistroUsuario personaDAO;
    private Persona usuarioLogueado;
    private List<Libro> librosDisponibles;
    private List<Persona> usuariosDisponibles;
    private javax.swing.DefaultListModel<String> modeloListaLibros;
    private javax.swing.DefaultListModel<String> modeloListaUsuarios;
 
    public vista2(Persona usuario) {
        this.usuarioLogueado = usuario;
        initComponents();
 
        // Configurar imagen
        foto1.setIcon(new javax.swing.ImageIcon(
            new javax.swing.ImageIcon(getClass().getResource("/imagenes/pinterest1.png"))
            .getImage().getScaledInstance(350, 500, java.awt.Image.SCALE_SMOOTH)));
        foto1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
 
        // Inicializar DAOs y cargar datos
        inicializar();
 
        // Configurar segun rol
        configurarSegunRol();
    }
 
    /**
     * Constructor vacio (para compatibilidad con NetBeans Design)
     */
    public vista2() {
        this(null);
    }
 
    /**
     * Inicializar DAOs, modelos de listas y listeners de busqueda
     */
    private void inicializar() {
        prestamoDAO = com.mycompany.biblioteca_digital.servicio.AppContext.getInstance().getPrestamoControl();
        libroDAO    = com.mycompany.biblioteca_digital.servicio.AppContext.getInstance().getLibroOpciones();
        personaDAO  = com.mycompany.biblioteca_digital.servicio.AppContext.getInstance().getRegistroUsuario();
 
        // Conectar modelos a las JList
        modeloListaLibros = new javax.swing.DefaultListModel<>();
        listaLibross.setModel(modeloListaLibros);
 
        modeloListaUsuarios = new javax.swing.DefaultListModel<>();
        listaUsuarios.setModel(modeloListaUsuarios);
 
        // Conectar keyReleased a los campos de busqueda
        txtBuscarLibro.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                // Ignorar el texto de placeholder al filtrar
                if (!txtBuscarLibro.getText().equals("Buscar libro...")) {
                    filtrarLibros(txtBuscarLibro.getText());
                }
            }
        });
 
        txtBuscarUsuario.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent evt) {
                if (!txtBuscarUsuario.getText().equals("Buscar usuario...")) {
                    filtrarUsuarios(txtBuscarUsuario.getText());
                }
            }
        });
 
        // Placeholder: texto superpuesto que se borra al hacer clic
        // y reaparece si el campo queda vacio (incluso al volver de otro panel)
        configurarPlaceholder(txtBuscarLibro, "Buscar libro...");
        configurarPlaceholder(txtBuscarUsuario, "Buscar usuario...");
 
        cargarUsuarios();
        cargarLibros();
    }
 
    /**
     * Configura un JTextField para que muestre un texto de ayuda (placeholder)
     * en gris cuando esta vacio y sin foco, y se limpie al hacer clic.
     */
    private void configurarPlaceholder(javax.swing.JTextField campo, String placeholder) {
        campo.setText(placeholder);
        campo.setForeground(java.awt.Color.GRAY);
 
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (campo.getText().equals(placeholder)) {
                    campo.setText("");
                    campo.setForeground(java.awt.Color.BLACK);
                }
            }
 
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (campo.getText().trim().isEmpty()) {
                    campo.setText(placeholder);
                    campo.setForeground(java.awt.Color.GRAY);
                }
            }
        });
    }
 
    /**
     * Configurar interfaz segun el rol del usuario
     */
    private void configurarSegunRol() {
        if (usuarioLogueado == null) return;
 
        if ("USUARIO".equalsIgnoreCase(usuarioLogueado.getTipo())) {
            // Ocultar busqueda de usuarios: el usuario solo se presta a si mismo
            txtBuscarUsuario.setVisible(false);
            scrollUsuarios.setVisible(false);
            texto3.setText("Usuario " + usuarioLogueado.getNombre()
                         + " " + usuarioLogueado.getApellido());
        } else {
            txtBuscarUsuario.setVisible(true);
            scrollUsuarios.setVisible(true);
            texto3.setText("Usuarios");
        }
    }
 
    /**
     * Cargar la lista base de usuarios activos con rol USUARIO
     */
    private void cargarUsuarios() {
        usuariosDisponibles = personaDAO.obtenerTodos().stream()
            .filter(p -> p.isActivo() && "USUARIO".equals(p.getTipo()))
            .collect(Collectors.toList());
        filtrarUsuarios("");
    }
 
    private void filtrarUsuarios(String texto) {
        modeloListaUsuarios.clear();
        String t = texto.toLowerCase().trim();
        for (Persona p : usuariosDisponibles) {
            boolean coincide = t.isEmpty()
                || p.getNombre().toLowerCase().contains(t)
                || p.getApellido().toLowerCase().contains(t)
                || p.getCedula().contains(t)
                || p.getUsuario().toLowerCase().contains(t);
            if (coincide) {
                modeloListaUsuarios.addElement(
                    p.getIdPersona() + " - " +
                    p.getNombre() + " " + p.getApellido() +
                    " (" + p.getCedula() + ")"
                );
            }
        }
    }
 
    /**
     * Cargar la lista base de libros disponibles
     */
    private void cargarLibros() {
        librosDisponibles = libroDAO.obtenerLibrosDisponibles();
        filtrarLibros("");
    }
 
    private void filtrarLibros(String texto) {
        modeloListaLibros.clear();
        String t = texto.toLowerCase().trim();
        for (Libro libro : librosDisponibles) {
            boolean coincide = t.isEmpty()
                || libro.getTitulo().toLowerCase().contains(t)
                || libro.getAutor().toLowerCase().contains(t)
                || libro.getIsbn().toLowerCase().contains(t);
            if (coincide && libro.estaDisponible()) {
                modeloListaLibros.addElement(
                    libro.getIdLibro() + " - " +
                    libro.getTitulo() + " por " + libro.getAutor() +
                    " (" + libro.getCantidadDisponible() + " disp.)"
                );
            }
        }
    }
 
    /**
     * Realizar un nuevo prestamo
     */
    private void realizarPrestamo() {
        try {
            if (usuarioLogueado == null) {
                JOptionPane.showMessageDialog(this,
                    "No hay usuario logueado\n\nDebe iniciar sesion para realizar prestamos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
 
            // Determinar que usuario hara el prestamo
            Usuario usuarioParaPrestamo;
 
            if ("USUARIO".equalsIgnoreCase(usuarioLogueado.getTipo())) {
                // Modo usuario: presta para si mismo
                usuarioParaPrestamo = (Usuario) usuarioLogueado;
            } else {
                // Modo admin/bibliotecario: usa el usuario seleccionado en la JList
                String usuarioSel = listaUsuarios.getSelectedValue();
                if (usuarioSel == null) {
                    JOptionPane.showMessageDialog(this,
                        "Por favor seleccione un usuario de la lista",
                        "Usuario No Seleccionado", JOptionPane.WARNING_MESSAGE);
                    return;
                }
 
                int idUsuario;
                try {
                    idUsuario = Integer.parseInt(usuarioSel.split(" - ")[0].trim());
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this,
                        "Error al procesar la seleccion del usuario",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
 
                Persona persona = personaDAO.buscarPorId(idUsuario);
                if (persona == null || !(persona instanceof Usuario)) {
                    JOptionPane.showMessageDialog(this,
                        "Usuario no encontrado en la base de datos",
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                usuarioParaPrestamo = (Usuario) persona;
            }
 
            // Verificar limite de prestamos
            if (!usuarioParaPrestamo.puedePedirLibros()) {
                JOptionPane.showMessageDialog(this,
                    "El usuario alcanzo el limite de libros prestados\n" +
                    "Prestados: " + usuarioParaPrestamo.getLibrosPrestados() + "/" +
                    usuarioParaPrestamo.getMaxLibrosPrestamo(),
                    "Limite Alcanzado", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            // Verificar seleccion de libro
            String libroSel = listaLibross.getSelectedValue();
            if (libroSel == null) {
                JOptionPane.showMessageDialog(this,
                    "Por favor seleccione un libro de la lista",
                    "Libro No Seleccionado", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            int idLibro;
            try {
                idLibro = Integer.parseInt(libroSel.split(" - ")[0].trim());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error al procesar la seleccion del libro",
                    "Error de Seleccion", JOptionPane.ERROR_MESSAGE);
                return;
            }
 
            Libro libro = libroDAO.buscarPorId(idLibro);
            if (libro == null) {
                JOptionPane.showMessageDialog(this,
                    "Libro no encontrado en la base de datos\n\nID del libro: " + idLibro,
                    "Libro No Encontrado", JOptionPane.ERROR_MESSAGE);
                return;
            }
 
            if (libro.getCantidadDisponible() <= 0) {
                JOptionPane.showMessageDialog(this,
                    "Libro no disponible\n\n" +
                    "Titulo: " + libro.getTitulo() + "\n" +
                    "Autor: " + libro.getAutor() + "\n" +
                    "Cantidad disponible: 0",
                    "No Disponible", JOptionPane.WARNING_MESSAGE);
                return;
            }
 
            // Crear el prestamo
            Prestamo prestamo = new Prestamo();
            prestamo.setUsuario(usuarioParaPrestamo);
            prestamo.setLibro(libro);
            prestamo.setFechaPrestamo(LocalDate.now());
            prestamo.setFechaDevolucionEsperada(LocalDate.now().plusDays(7));
            prestamo.setEstado("ACTIVO");
 
            // OJO: PrestamoControl.insertar(prestamo) ya llama internamente a
            // libro.prestar(), que decrementa cantidadDisponible por si solo.
            // NO hay que volver a llamar a libroDAO.actualizarDisponibilidad aqui,
            // o se restaria dos veces (doble descuento).
            boolean exito = prestamoDAO.insertar(prestamo);
 
            if (exito) {
                JOptionPane.showMessageDialog(this,
                    "PRESTAMO REALIZADO EXITOSAMENTE\n\n" +
                    "--------------------------------\n" +
                    "LIBRO: " + libro.getTitulo() + "\n" +
                    "Autor: " + libro.getAutor() + "\n\n" +
                    "USUARIO: " + usuarioParaPrestamo.getNombre() + " " +
                                  usuarioParaPrestamo.getApellido() + "\n\n" +
                    "Fecha prestamo: " + prestamo.getFechaPrestamo() + "\n" +
                    "Devolucion: " + prestamo.getFechaDevolucionEsperada(),
                    "Prestamo Exitoso", JOptionPane.INFORMATION_MESSAGE);
                limpiarCampos();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Error al realizar el prestamo\n\nNo se pudo guardar el prestamo en la base de datos.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
 
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Error inesperado: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
 
    /**
     * Limpiar campos del formulario
     */
    private void limpiarCampos() {
        txtBuscarLibro.setText("");
        txtBuscarUsuario.setText("");
        librosDisponibles = libroDAO.obtenerLibrosDisponibles();
        filtrarLibros("");
        filtrarUsuarios("");
        listaLibross.clearSelection();
        listaUsuarios.clearSelection();
    }
 
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        bg = new javax.swing.JPanel();
        jSeparator1 = new javax.swing.JSeparator();
        foto1 = new javax.swing.JLabel();
        texto3 = new javax.swing.JLabel();
        texto4 = new javax.swing.JLabel();
        prestar = new javax.swing.JButton();
        paleta = new javax.swing.JLabel();
        titulo3 = new javax.swing.JLabel();
        scrollLibros = new javax.swing.JScrollPane();
        listaLibross = new javax.swing.JList<>();
        scrollUsuarios = new javax.swing.JScrollPane();
        listaUsuarios = new javax.swing.JList<>();
        txtBuscarUsuario = new javax.swing.JTextField();
        txtBuscarLibro = new javax.swing.JTextField();

        setPreferredSize(new java.awt.Dimension(706, 457));

        bg.setBackground(new java.awt.Color(255, 255, 255));
        bg.setForeground(new java.awt.Color(204, 0, 51));
        bg.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jSeparator1.setBackground(new java.awt.Color(153, 0, 51));
        jSeparator1.setForeground(new java.awt.Color(204, 0, 51));
        jSeparator1.setOrientation(javax.swing.SwingConstants.VERTICAL);
        bg.add(jSeparator1, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 10, 40, 550));

        foto1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/pinterest1.png"))); // NOI18N
        foto1.setMaximumSize(new java.awt.Dimension(1200, 1200));
        foto1.setPreferredSize(new java.awt.Dimension(1200, 1200));
        bg.add(foto1, new org.netbeans.lib.awtextra.AbsoluteConstraints(-30, -220, 400, 1030));

        texto3.setBackground(new java.awt.Color(0, 51, 102));
        texto3.setFont(new java.awt.Font("STZhongsong", 0, 18)); // NOI18N
        texto3.setForeground(new java.awt.Color(0, 51, 102));
        texto3.setText("Usuario:");
        bg.add(texto3, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 180, 250, 30));

        texto4.setFont(new java.awt.Font("STZhongsong", 0, 18)); // NOI18N
        texto4.setForeground(new java.awt.Color(0, 51, 102));
        texto4.setText("Libros");
        bg.add(texto4, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 270, 200, 30));

        prestar.setBackground(new java.awt.Color(0, 51, 102));
        prestar.setFont(new java.awt.Font("Segoe UI Semibold", 1, 18)); // NOI18N
        prestar.setForeground(new java.awt.Color(255, 255, 255));
        prestar.setText("Realizar Prestamo");
        prestar.setBorder(null);
        prestar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        prestar.addActionListener(this::prestarActionPerformed);
        bg.add(prestar, new org.netbeans.lib.awtextra.AbsoluteConstraints(440, 480, 200, 60));

        paleta.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/paleta.png"))); // NOI18N
        paleta.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 78, 1, 56, new java.awt.Color(0, 0, 0)));
        paleta.setMaximumSize(new java.awt.Dimension(300, 256));
        paleta.setMinimumSize(new java.awt.Dimension(300, 256));
        paleta.setPreferredSize(new java.awt.Dimension(300, 200));
        bg.add(paleta, new org.netbeans.lib.awtextra.AbsoluteConstraints(390, 20, 290, 10));

        titulo3.setBackground(new java.awt.Color(0, 0, 0));
        titulo3.setFont(new java.awt.Font("Arial Rounded MT Bold", 1, 28)); // NOI18N
        titulo3.setForeground(new java.awt.Color(204, 0, 51));
        titulo3.setText("Panel Prestamo");
        bg.add(titulo3, new org.netbeans.lib.awtextra.AbsoluteConstraints(420, 60, 240, 40));

        listaLibross.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        scrollLibros.setViewportView(listaLibross);

        bg.add(scrollLibros, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 340, 270, 120));

        listaUsuarios.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        scrollUsuarios.setViewportView(listaUsuarios);

        bg.add(scrollUsuarios, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 170, 180, 110));

        txtBuscarUsuario.setText("Busqueda");
        bg.add(txtBuscarUsuario, new org.netbeans.lib.awtextra.AbsoluteConstraints(490, 130, 180, 40));

        txtBuscarLibro.setText("Busqueda");
        bg.add(txtBuscarLibro, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 300, 270, 40));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(bg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(bg, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void prestarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_prestarActionPerformed
        realizarPrestamo();
    }//GEN-LAST:event_prestarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bg;
    private javax.swing.JLabel foto1;
    private javax.swing.JSeparator jSeparator1;
    private java.awt.List listaLibros;
    private javax.swing.JList<String> listaLibross;
    private javax.swing.JList<String> listaUsuarios;
    private javax.swing.JLabel paleta;
    private javax.swing.JButton prestar;
    private javax.swing.JScrollPane scrollLibros;
    private java.awt.ScrollPane scrollPane1;
    private java.awt.ScrollPane scrollPane14;
    private javax.swing.JScrollPane scrollUsuarios;
    private javax.swing.JLabel texto3;
    private javax.swing.JLabel texto4;
    private javax.swing.JLabel titulo3;
    private javax.swing.JTextField txtBuscarLibro;
    private javax.swing.JTextField txtBuscarUsuario;
    // End of variables declaration//GEN-END:variables

   
        }
