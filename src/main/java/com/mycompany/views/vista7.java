package com.mycompany.views;
 
import com.mycompany.biblioteca_digital.modelo.Persona;
import com.mycompany.biblioteca_digital.modelo.ReservaSala;
import com.mycompany.biblioteca_digital.servicio.SalaControl;
import com.mycompany.biblioteca_digital.servicio.AppContext;
 
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import javax.swing.table.DefaultTableModel;
import java.awt.CardLayout;
import java.util.ArrayList;
import java.util.List;
 
public class vista7 extends javax.swing.JPanel {
 
    private SalaControl salaControl;
    private Persona personaActual;
    private DefaultTableModel modeloActivas;
    private JPanel panelContenedor;
    private CardLayout cardLayout;
 
    private static final java.time.format.DateTimeFormatter FORMATO_HORA =
            java.time.format.DateTimeFormatter.ofPattern("HH:mm");
 
    // ── Colores de estado ───────────────────────────────────────────────────
    private static final java.awt.Color COLOR_DISPONIBLE_BG  = new java.awt.Color(234, 243, 222);
    private static final java.awt.Color COLOR_DISPONIBLE_FG  = new java.awt.Color(39,  80,  10);
    private static final java.awt.Color COLOR_OCUPADA_BG     = new java.awt.Color(252, 235, 235);
    private static final java.awt.Color COLOR_OCUPADA_FG     = new java.awt.Color(121, 31,  31);
 
    // ────────────────────────── Constructores ───────────────────────────────
    public vista7() {
        initComponents();
        inicializar();
    }
 
    public vista7(JPanel panelContenedor, CardLayout cardLayout) {
        initComponents();
        this.panelContenedor = panelContenedor;
        this.cardLayout      = cardLayout;
        inicializar();
    }
 
    public vista7(Persona usuario) {
        initComponents();
        this.personaActual = usuario;
        inicializar();
    }
 
    public vista7(Persona usuario, JPanel panelContenedor, CardLayout cardLayout) {
        initComponents();
        this.personaActual   = usuario;
        this.panelContenedor = panelContenedor;
        this.cardLayout      = cardLayout;
        inicializar();
    }
 
    // ────────────────────────── Inicialización ──────────────────────────────
 
    private void inicializar() {
        try {
            salaControl = AppContext.getInstance().getSalaControl();
 
            configurarTablas();
            configurarBadgesIniciales();
            escalarImagenesBotones();
            escalarIconosSalas();
            limpiarTextosIconos();
 
            tblReservas.setFocusable(false);
            tblReservas.setCellSelectionEnabled(false);
 
            actualizarVista();
 
            System.out.println("vista7 — Panel Salas inicializado correctamente");
 
        } catch (Exception e) {
            System.err.println("Error al inicializar vista7: " + e.getMessage());
            e.printStackTrace();
        }
    }
 
    /** Quita el texto "jLabel3" que NetBeans pone por defecto en los JLabel de íconos. */
    private void limpiarTextosIconos() {
        lblIconoSala1.setText("");
        lblIconoSala2.setText("");
        lblIconoSala3.setText("");
        lblIconoSala4.setText("");
        lblIconoSala5.setText("");
    }
 
    /** Pone color y texto inicial "● Disponible" en los 5 badges. */
    private void configurarBadgesIniciales() {
      javax.swing.JLabel[] badges = { lbleEstadoSala1, lblEstadoSala2, lblEstadoSala3,
                                    lblEstadoSala4, lblEstadoSala5 };
    for (javax.swing.JLabel lbl : badges) {
        lbl.setOpaque(true);
        lbl.setText("● Disponible");
        lbl.setBackground(COLOR_DISPONIBLE_BG);
        lbl.setForeground(COLOR_DISPONIBLE_FG);
        // ← agregar esto
        lbl.setBorder(javax.swing.BorderFactory
            .createLineBorder(new java.awt.Color(39, 80, 10), 1, true));
        lbl.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
    }
    }
 
    /** Escala las imágenes de los botones Reservar y Liberar. */
    private void escalarImagenesBotones() {
        try {
            botonnuevo1.setIcon(new javax.swing.ImageIcon(
                new javax.swing.ImageIcon(getClass().getResource("/imagenes/reservar.png"))
                    .getImage().getScaledInstance(60, 40, java.awt.Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            System.out.println("No se pudo escalar ícono de botonnuevo1");
        }
        try {
            botonliberar.setIcon(new javax.swing.ImageIcon(
                new javax.swing.ImageIcon(getClass().getResource("/imagenes/liberar.png"))
                    .getImage().getScaledInstance(60, 40, java.awt.Image.SCALE_SMOOTH)));
        } catch (Exception e) {
            System.out.println("No se pudo escalar ícono de botonliberar");
        }
    }
    /** Escala las imágenes de los íconos de cada sala. */
private void escalarIconosSalas() {
    int ancho = 60;
    int alto  = 60;

    javax.swing.JLabel[] iconos = {
        lblIconoSala1, lblIconoSala2, lblIconoSala3,
        lblIconoSala4, lblIconoSala5
    };
    String[] imagenes = {
        "/imagenes/computadoras.png",
        "/imagenes/peliculas.png",
        "/imagenes/juegos.png",
        "/imagenes/salalectura.png",
        "/imagenes/conferencias.png"
    };

    for (int i = 0; i < iconos.length; i++) {
        try {
            iconos[i].setIcon(new javax.swing.ImageIcon(
                new javax.swing.ImageIcon(getClass().getResource(imagenes[i]))
                    .getImage().getScaledInstance(ancho, alto, java.awt.Image.SCALE_SMOOTH)));
            iconos[i].setText("");
        } catch (Exception e) {
            System.out.println("No se pudo escalar ícono: " + imagenes[i]);
        }
    }
}
 
    // ────────────────────────── Tabla ───────────────────────────────────────
 
    private void configurarTablas() {
        String[] columnas = {"ID", "Sala", "Usuario", "Fecha", "Hora entrada", "Estado"};
 
        modeloActivas = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblReservas.setModel(modeloActivas);
 
        // Ancho de columnas
        tblReservas.getColumnModel().getColumn(0).setPreferredWidth(30);
        tblReservas.getColumnModel().getColumn(1).setPreferredWidth(40);
        tblReservas.getColumnModel().getColumn(2).setPreferredWidth(130);
        tblReservas.getColumnModel().getColumn(3).setPreferredWidth(90);
        tblReservas.getColumnModel().getColumn(4).setPreferredWidth(90);
        tblReservas.getColumnModel().getColumn(5).setPreferredWidth(80);
    }
 
    // ────────────────────────── Actualizar vista ────────────────────────────
 
    /** Refresca tabla + badges. Llamar desde otras vistas si es necesario. */
    public void actualizarVista() {
        cargarReservasActivas();
        actualizarBadges();
    }
 
    private void cargarReservasActivas() {
        modeloActivas.setRowCount(0);
        for (ReservaSala r : salaControl.obtenerTodasReservasActivas()) {
            modeloActivas.addRow(new Object[]{
                r.getIdReserva(),
                "Sala " + r.getNumeroSala(),
                nombreParaTabla(r.getPersona()),
                r.getFecha().toString(),
                r.getHoraEntrada().format(FORMATO_HORA),
                r.getEstado()
            });
        }
    }
 
    /** Devuelve "Admin" para administradores o nombre completo para usuarios. */
    private String nombreParaTabla(Persona persona) {
        if (persona == null) return "N/A";
        if ("ADMINISTRADOR".equalsIgnoreCase(persona.getTipo())) return "Admin";
        return persona.getNombre() + " " + persona.getApellido();
    }
    private String obtenerNombreOcupanteSala(int sala) {
    ReservaSala r = salaControl.obtenerReservaActivaDeSala(sala);
    if (r == null) return "Desconocido";
    return nombreParaTabla(r.getPersona());
}
 
    /** Actualiza color y texto de los 5 badges según estado real de cada sala. */
    private void actualizarBadges() {
          JLabel[] badges = { lbleEstadoSala1, lblEstadoSala2, lblEstadoSala3,
                        lblEstadoSala4, lblEstadoSala5 };

    for (int sala = 1; sala <= 5; sala++) {
        JLabel lbl = badges[sala - 1];
        lbl.setOpaque(true);

        int capacidad = salaControl.getCapacidadSala(sala);

        if (capacidad > 1) {
            // Sala multi-ocupante (Sala 1 - Computadoras)
            int disponibles = salaControl.contarDisponiblesSala(sala);

            if (disponibles <= 0) {
                lbl.setText("\u25CF Ocupada (0/" + capacidad + ")");
                lbl.setBackground(COLOR_OCUPADA_BG);
                lbl.setForeground(COLOR_OCUPADA_FG);
                lbl.setBorder(javax.swing.BorderFactory
                    .createLineBorder(new java.awt.Color(121, 31, 31), 1, true));
            } else {
                lbl.setText("\u25CF " + disponibles + "/" + capacidad + " disponibles");
                lbl.setBackground(COLOR_DISPONIBLE_BG);
                lbl.setForeground(COLOR_DISPONIBLE_FG);
                lbl.setBorder(javax.swing.BorderFactory
                    .createLineBorder(new java.awt.Color(39, 80, 10), 1, true));
            }
        } else {
            // Salas de un solo ocupante (2 a 5) - comportamiento original
            if (salaControl.salaLlena(sala)) {
                String nombre = obtenerNombreOcupanteSala(sala);
                lbl.setText("\u25CF Ocupada: " + nombre);
                lbl.setBackground(COLOR_OCUPADA_BG);
                lbl.setForeground(COLOR_OCUPADA_FG);
                lbl.setBorder(javax.swing.BorderFactory
                    .createLineBorder(new java.awt.Color(121, 31, 31), 1, true));
            } else {
                lbl.setText("\u25CF Disponible");
                lbl.setBackground(COLOR_DISPONIBLE_BG);
                lbl.setForeground(COLOR_DISPONIBLE_FG);
                lbl.setBorder(javax.swing.BorderFactory
                    .createLineBorder(new java.awt.Color(39, 80, 10), 1, true));
            }
        }
            lbl.repaint();
        }
    }
 
    // ────────────────────────── Acciones botones ────────────────────────────
 
    private void reservarSalaAccion() {
     
    if (personaActual == null) {
        JOptionPane.showMessageDialog(this,
            "No se pudo identificar al usuario logueado.",
            "Error", JOptionPane.ERROR_MESSAGE);
        return;
    }

    // Armar lista de salas disponibles con nombre
    String[] nombresSalas = {
        "Sala 1 — Computadoras",
        "Sala 2 — Multimedia",
        "Sala 3 — Juegos de mesa",
        "Sala 4 — Lectura",
        "Sala 5 — Conferencias"
    };

    List<String> disponiblesNombre = new ArrayList<>();
    List<Integer> disponiblesNum   = new ArrayList<>();

    // CAMBIO: antes decia salaTieneReservaActiva(sala)
    for (int sala = 1; sala <= 5; sala++) {
        if (!salaControl.salaLlena(sala)) {
            int disponibles = salaControl.contarDisponiblesSala(sala);
            int capacidad = salaControl.getCapacidadSala(sala);
            String etiqueta = nombresSalas[sala - 1];
            if (capacidad > 1) {
                etiqueta += " (" + disponibles + "/" + capacidad + " disponibles)";
            }
            disponiblesNombre.add(etiqueta);
            disponiblesNum.add(sala);
        }
    }

    if (disponiblesNombre.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "No hay salas disponibles en este momento.",
            "Sin disponibilidad", JOptionPane.WARNING_MESSAGE);
        return;
    }

    String[] opciones = disponiblesNombre.toArray(new String[0]);
    String elegida = (String) JOptionPane.showInputDialog(
            this,
            "Selecciona la sala que deseas reservar:",
            "Reservar sala",
            JOptionPane.QUESTION_MESSAGE,
            null,
            opciones,
            opciones[0]);

    if (elegida == null) return;

    int salaNum = disponiblesNum.get(disponiblesNombre.indexOf(elegida));
    ReservaSala reserva = salaControl.reservarSala(personaActual, salaNum);

    if (reserva != null) {
        int capacidad = salaControl.getCapacidadSala(salaNum);
        String mensaje = nombresSalas[salaNum - 1] + " reservada exitosamente.\nHora: "
                + reserva.getHoraEntrada().format(FORMATO_HORA);

        // Si la sala maneja varios cupos (Sala 1 - Computadoras), agrega el conteo restante
        if (capacidad > 1) {
            int disponibles = salaControl.contarDisponiblesSala(salaNum);
            mensaje += "\nCupos restantes: " + disponibles + "/" + capacidad;
        }

        JOptionPane.showMessageDialog(this,
            mensaje,
            "Reserva exitosa", JOptionPane.INFORMATION_MESSAGE);
        actualizarVista();
    } else {
        JOptionPane.showMessageDialog(this,
            "No se pudo reservar la sala.\n"
            + "Verifica que no tengas ya otra reserva activa.",
            "Error al reservar", JOptionPane.ERROR_MESSAGE);
    }
}
 
    private void liberarSalaAccion() {
        // Solo admin puede liberar
        if (personaActual == null
                || !"ADMINISTRADOR".equalsIgnoreCase(personaActual.getTipo())) {
            JOptionPane.showMessageDialog(this,
                "Acerquese a retirar su cedula para liberar la Sala.",
                "Acción no permitida", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        int fila = tblReservas.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                "Selecciona una fila de la tabla para liberar la sala.",
                "Ninguna reserva seleccionada", JOptionPane.WARNING_MESSAGE);
            return;
        }
 
        int idReserva  = (int) modeloActivas.getValueAt(fila, 0);
        String salaNom = (String) modeloActivas.getValueAt(fila, 1);
 
        int confirmar = JOptionPane.showConfirmDialog(this,
            "¿Confirmas liberar " + salaNom + "?",
            "Confirmar liberación", JOptionPane.YES_NO_OPTION);
 
        if (confirmar != JOptionPane.YES_OPTION) return;
 
        boolean ok = salaControl.liberarSala(idReserva);
 
        if (ok) {
            JOptionPane.showMessageDialog(this,
                salaNom + " liberada exitosamente.",
                "Liberación exitosa", JOptionPane.INFORMATION_MESSAGE);
            actualizarVista();
        } else {
            JOptionPane.showMessageDialog(this,
                "No se pudo liberar. La reserva ya no existe.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }


    
   
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jScrollPane3 = new javax.swing.JScrollPane();
        bg = new javax.swing.JPanel();
        paleta1 = new javax.swing.JLabel();
        botonnuevo1 = new javax.swing.JButton();
        botonliberar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        titulo5 = new javax.swing.JLabel();
        titulo7 = new javax.swing.JLabel();
        spReservas = new javax.swing.JScrollPane();
        tblReservas = new javax.swing.JTable();
        pnlSalas = new javax.swing.JPanel();
        pnlSala2 = new javax.swing.JPanel();
        lblNombreSala2 = new javax.swing.JLabel();
        lblIconoSala2 = new javax.swing.JLabel();
        lblPuntoRojo = new javax.swing.JLabel();
        lblDetalleSala2 = new javax.swing.JLabel();
        pnlEstadoSala2 = new javax.swing.JPanel();
        lblEstadoSala2 = new javax.swing.JLabel();
        pnlSala1 = new javax.swing.JPanel();
        lblIconoSala1 = new javax.swing.JLabel();
        lblNombreSala1 = new javax.swing.JLabel();
        lblTipoSala1 = new javax.swing.JLabel();
        lblDetalleSala1 = new javax.swing.JLabel();
        pnlEstadoSala1 = new javax.swing.JPanel();
        lbleEstadoSala1 = new javax.swing.JLabel();
        pnlSala3 = new javax.swing.JPanel();
        lblIconoSala3 = new javax.swing.JLabel();
        lblNombreSala3 = new javax.swing.JLabel();
        lblTipoSala3 = new javax.swing.JLabel();
        lblDetalleSala3 = new javax.swing.JLabel();
        pnlEstadoSala3 = new javax.swing.JPanel();
        lblEstadoSala3 = new javax.swing.JLabel();
        pnlSala4 = new javax.swing.JPanel();
        lblIconoSala4 = new javax.swing.JLabel();
        lblNombreSala4 = new javax.swing.JLabel();
        lblTipoSala4 = new javax.swing.JLabel();
        lblDetalleSala4 = new javax.swing.JLabel();
        pnlEstadoSala4 = new javax.swing.JPanel();
        lblEstadoSala4 = new javax.swing.JLabel();
        pnSala5 = new javax.swing.JPanel();
        lblIconoSala5 = new javax.swing.JLabel();
        lblNombreSala5 = new javax.swing.JLabel();
        lblTipoSala5 = new javax.swing.JLabel();
        lblDetalleSala5 = new javax.swing.JLabel();
        pnlEstadoSala5 = new javax.swing.JPanel();
        lblEstadoSala5 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();

        setPreferredSize(new java.awt.Dimension(706, 457));

        bg.setBackground(new java.awt.Color(255, 255, 255));
        bg.setForeground(new java.awt.Color(204, 0, 51));
        bg.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mousePressed(java.awt.event.MouseEvent evt) {
                bgMousePressed(evt);
            }
        });
        bg.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        paleta1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/paleta.png"))); // NOI18N
        paleta1.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 78, 1, 56, new java.awt.Color(0, 0, 0)));
        paleta1.setMaximumSize(new java.awt.Dimension(300, 256));
        paleta1.setMinimumSize(new java.awt.Dimension(300, 256));
        paleta1.setPreferredSize(new java.awt.Dimension(300, 200));
        bg.add(paleta1, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 20, 330, 10));

        botonnuevo1.setBackground(new java.awt.Color(0, 51, 153));
        botonnuevo1.setForeground(new java.awt.Color(255, 255, 255));
        botonnuevo1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/reservar.png"))); // NOI18N
        botonnuevo1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 51, 153), 1, true));
        botonnuevo1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonnuevo1.addActionListener(this::botonnuevo1ActionPerformed);
        bg.add(botonnuevo1, new org.netbeans.lib.awtextra.AbsoluteConstraints(40, 510, 80, 30));

        botonliberar.setBackground(new java.awt.Color(70, 70, 70));
        botonliberar.setForeground(new java.awt.Color(255, 255, 255));
        botonliberar.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/icono3_1.png"))); // NOI18N
        botonliberar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(70, 70, 70), 1, true));
        botonliberar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        botonliberar.addActionListener(this::botonliberarActionPerformed);
        bg.add(botonliberar, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 510, 80, 30));

        jLabel1.setFont(new java.awt.Font("STZhongsong", 1, 18)); // NOI18N
        jLabel1.setText("Reservar");
        bg.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 520, 100, 20));

        jLabel2.setFont(new java.awt.Font("STZhongsong", 1, 18)); // NOI18N
        jLabel2.setText("Liberar");
        bg.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(370, 520, 70, 20));

        titulo5.setBackground(new java.awt.Color(0, 0, 0));
        titulo5.setFont(new java.awt.Font("Arial Rounded MT Bold", 1, 28)); // NOI18N
        titulo5.setForeground(new java.awt.Color(204, 0, 51));
        titulo5.setText("Panel Salas Multiples");
        bg.add(titulo5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 0, 360, 40));

        titulo7.setBackground(new java.awt.Color(0, 0, 0));
        titulo7.setFont(new java.awt.Font("Arial Rounded MT Bold", 1, 14)); // NOI18N
        titulo7.setText("RESERVAS ACTIVAS HOY");
        bg.add(titulo7, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 300, 200, 30));

        tblReservas.setBackground(new java.awt.Color(0, 51, 102));
        tblReservas.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        tblReservas.setForeground(new java.awt.Color(255, 255, 255));
        tblReservas.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        tblReservas.setRowHeight(26);
        tblReservas.setSelectionBackground(new java.awt.Color(153, 153, 153));
        tblReservas.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tblReservas.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tblReservas.setShowGrid(true);
        tblReservas.setShowVerticalLines(false);
        spReservas.setViewportView(tblReservas);

        bg.add(spReservas, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 340, 700, 160));

        pnlSalas.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        pnlSalas.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        pnlSala2.setBackground(new java.awt.Color(255, 255, 255));
        pnlSala2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblNombreSala2.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        lblNombreSala2.setText("Sala 2");

        lblIconoSala2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/peliculas.png"))); // NOI18N
        lblIconoSala2.setText("jLabel3");

        lblPuntoRojo.setText("Multimedia");

        lblDetalleSala2.setText("Cap 30 personas - Proyector 4k");

        pnlEstadoSala2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        lblEstadoSala2.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        javax.swing.GroupLayout pnlEstadoSala2Layout = new javax.swing.GroupLayout(pnlEstadoSala2);
        pnlEstadoSala2.setLayout(pnlEstadoSala2Layout);
        pnlEstadoSala2Layout.setHorizontalGroup(
            pnlEstadoSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        pnlEstadoSala2Layout.setVerticalGroup(
            pnlEstadoSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlSala2Layout = new javax.swing.GroupLayout(pnlSala2);
        pnlSala2.setLayout(pnlSala2Layout);
        pnlSala2Layout.setHorizontalGroup(
            pnlSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSala2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoSala2, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblDetalleSala2)
                    .addGroup(pnlSala2Layout.createSequentialGroup()
                        .addGroup(pnlSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNombreSala2)
                            .addComponent(lblPuntoRojo, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(pnlEstadoSala2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(18, Short.MAX_VALUE))
        );
        pnlSala2Layout.setVerticalGroup(
            pnlSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSala2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIconoSala2, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlSala2Layout.createSequentialGroup()
                        .addGroup(pnlSala2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(pnlSala2Layout.createSequentialGroup()
                                .addComponent(lblNombreSala2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblPuntoRojo))
                            .addComponent(pnlEstadoSala2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblDetalleSala2)))
                .addGap(56, 56, 56))
        );

        pnlSalas.add(pnlSala2, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 0, 350, 90));

        pnlSala1.setBackground(new java.awt.Color(255, 255, 255));
        pnlSala1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblIconoSala1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/computadoras.png"))); // NOI18N
        lblIconoSala1.setText("jLabel3");

        lblNombreSala1.setBackground(new java.awt.Color(0, 0, 0));
        lblNombreSala1.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        lblNombreSala1.setText("Sala 1");

        lblTipoSala1.setText("Computadoras");

        lblDetalleSala1.setText("10 PCs");

        pnlEstadoSala1.setBackground(new java.awt.Color(255, 255, 255));
        pnlEstadoSala1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));
        pnlEstadoSala1.setForeground(new java.awt.Color(39, 80, 10));

        lbleEstadoSala1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        javax.swing.GroupLayout pnlEstadoSala1Layout = new javax.swing.GroupLayout(pnlEstadoSala1);
        pnlEstadoSala1.setLayout(pnlEstadoSala1Layout);
        pnlEstadoSala1Layout.setHorizontalGroup(
            pnlEstadoSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lbleEstadoSala1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 107, Short.MAX_VALUE)
        );
        pnlEstadoSala1Layout.setVerticalGroup(
            pnlEstadoSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lbleEstadoSala1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlSala1Layout = new javax.swing.GroupLayout(pnlSala1);
        pnlSala1.setLayout(pnlSala1Layout);
        pnlSala1Layout.setHorizontalGroup(
            pnlSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSala1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoSala1, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSala1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblNombreSala1))
                    .addComponent(lblTipoSala1, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(pnlSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSala1Layout.createSequentialGroup()
                        .addGap(36, 36, 36)
                        .addComponent(pnlEstadoSala1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(19, 19, 19))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSala1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblDetalleSala1, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(48, 48, 48))))
        );
        pnlSala1Layout.setVerticalGroup(
            pnlSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSala1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addGroup(pnlSala1Layout.createSequentialGroup()
                        .addComponent(lblNombreSala1)
                        .addGap(2, 2, 2))
                    .addGroup(pnlSala1Layout.createSequentialGroup()
                        .addGroup(pnlSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblIconoSala1, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pnlEstadoSala1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlSala1Layout.createSequentialGroup()
                                .addGap(40, 40, 40)
                                .addGroup(pnlSala1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(lblTipoSala1)
                                    .addComponent(lblDetalleSala1, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(25, 25, 25))
        );

        pnlSalas.add(pnlSala1, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 0, 350, 90));

        pnlSala3.setBackground(new java.awt.Color(255, 255, 255));
        pnlSala3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblIconoSala3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/juegos.png"))); // NOI18N
        lblIconoSala3.setText("jLabel3");

        lblNombreSala3.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        lblNombreSala3.setText("Sala 3");

        lblTipoSala3.setText("Juegos de mesa ");

        lblDetalleSala3.setText(" Cap 12 pers. Ajedrez, Uno, scrabble,etc");

        pnlEstadoSala3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        lblEstadoSala3.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        javax.swing.GroupLayout pnlEstadoSala3Layout = new javax.swing.GroupLayout(pnlEstadoSala3);
        pnlEstadoSala3.setLayout(pnlEstadoSala3Layout);
        pnlEstadoSala3Layout.setHorizontalGroup(
            pnlEstadoSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 104, Short.MAX_VALUE)
        );
        pnlEstadoSala3Layout.setVerticalGroup(
            pnlEstadoSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlSala3Layout = new javax.swing.GroupLayout(pnlSala3);
        pnlSala3.setLayout(pnlSala3Layout);
        pnlSala3Layout.setHorizontalGroup(
            pnlSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSala3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoSala3, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(pnlSala3Layout.createSequentialGroup()
                        .addGroup(pnlSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNombreSala3)
                            .addComponent(lblTipoSala3))
                        .addGap(33, 33, 33)
                        .addComponent(pnlEstadoSala3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(lblDetalleSala3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        pnlSala3Layout.setVerticalGroup(
            pnlSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSala3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlSala3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSala3Layout.createSequentialGroup()
                        .addComponent(lblNombreSala3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(lblTipoSala3))
                    .addGroup(pnlSala3Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(pnlEstadoSala3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblDetalleSala3)
                .addGap(10, 10, 10))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSala3Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblIconoSala3, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        pnlSalas.add(pnlSala3, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 90, 350, 80));

        pnlSala4.setBackground(new java.awt.Color(255, 255, 255));
        pnlSala4.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblIconoSala4.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/salalectura.png"))); // NOI18N
        lblIconoSala4.setText("jLabel3");

        lblNombreSala4.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        lblNombreSala4.setText("Sala 4");

        lblTipoSala4.setText("Lectura");

        lblDetalleSala4.setText("Silencio - capacidad 8 personas");

        pnlEstadoSala4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        lblEstadoSala4.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        javax.swing.GroupLayout pnlEstadoSala4Layout = new javax.swing.GroupLayout(pnlEstadoSala4);
        pnlEstadoSala4.setLayout(pnlEstadoSala4Layout);
        pnlEstadoSala4Layout.setHorizontalGroup(
            pnlEstadoSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala4, javax.swing.GroupLayout.PREFERRED_SIZE, 111, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        pnlEstadoSala4Layout.setVerticalGroup(
            pnlEstadoSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout pnlSala4Layout = new javax.swing.GroupLayout(pnlSala4);
        pnlSala4.setLayout(pnlSala4Layout);
        pnlSala4Layout.setHorizontalGroup(
            pnlSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlSala4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoSala4, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnlSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlSala4Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(lblDetalleSala4)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlSala4Layout.createSequentialGroup()
                        .addGroup(pnlSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNombreSala4)
                            .addGroup(pnlSala4Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(lblTipoSala4, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 43, Short.MAX_VALUE)
                        .addComponent(pnlEstadoSala4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20))))
        );
        pnlSala4Layout.setVerticalGroup(
            pnlSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSala4Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(pnlSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIconoSala4, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlSala4Layout.createSequentialGroup()
                        .addGroup(pnlSala4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(pnlSala4Layout.createSequentialGroup()
                                .addComponent(lblNombreSala4)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblTipoSala4))
                            .addComponent(pnlEstadoSala4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDetalleSala4)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlSalas.add(pnlSala4, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 90, 350, 80));

        pnSala5.setBackground(new java.awt.Color(255, 255, 255));
        pnSala5.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));

        lblIconoSala5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/imagenes/conferencias.png"))); // NOI18N
        lblIconoSala5.setText("jLabel3");

        lblNombreSala5.setBackground(new java.awt.Color(0, 0, 0));
        lblNombreSala5.setFont(new java.awt.Font("Verdana", 1, 14)); // NOI18N
        lblNombreSala5.setText("Sala 5");

        lblTipoSala5.setText("Conferencias");

        lblDetalleSala5.setText("Cap 50 personas - proyector - microfono");

        pnlEstadoSala5.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        lblEstadoSala5.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 1, true));

        javax.swing.GroupLayout pnlEstadoSala5Layout = new javax.swing.GroupLayout(pnlEstadoSala5);
        pnlEstadoSala5.setLayout(pnlEstadoSala5Layout);
        pnlEstadoSala5Layout.setHorizontalGroup(
            pnlEstadoSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 106, Short.MAX_VALUE)
        );
        pnlEstadoSala5Layout.setVerticalGroup(
            pnlEstadoSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(lblEstadoSala5, javax.swing.GroupLayout.DEFAULT_SIZE, 30, Short.MAX_VALUE)
        );

        jLabel3.setFont(new java.awt.Font("Segoe UI Black", 1, 13)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(0, 51, 153));
        jLabel3.setText("Entrega tu cedula fisica al ADMINISTRADOR ");

        jLabel4.setFont(new java.awt.Font("Tahoma", 0, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(204, 0, 51));
        jLabel4.setText("RECORDATORIO:");

        javax.swing.GroupLayout pnSala5Layout = new javax.swing.GroupLayout(pnSala5);
        pnSala5.setLayout(pnSala5Layout);
        pnSala5Layout.setHorizontalGroup(
            pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnSala5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblIconoSala5, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnSala5Layout.createSequentialGroup()
                        .addComponent(lblDetalleSala5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnSala5Layout.createSequentialGroup()
                        .addGroup(pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lblNombreSala5)
                            .addComponent(lblTipoSala5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(42, 42, 42)
                        .addComponent(pnlEstadoSala5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)))
                .addGroup(pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 311, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addGap(27, 27, 27))
        );
        pnSala5Layout.setVerticalGroup(
            pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnSala5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblIconoSala5, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnSala5Layout.createSequentialGroup()
                        .addGroup(pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(pnSala5Layout.createSequentialGroup()
                                .addComponent(lblNombreSala5)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblTipoSala5))
                            .addGroup(pnSala5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel4)
                                .addComponent(pnlEstadoSala5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(lblDetalleSala5))
                    .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(562, 562, 562))
        );

        pnlSalas.add(pnSala5, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 170, 700, 80));

        bg.add(pnlSalas, new org.netbeans.lib.awtextra.AbsoluteConstraints(-50, 50, 750, 250));

        jScrollPane3.setViewportView(bg);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 706, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 553, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

    private void botonliberarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonliberarActionPerformed
 liberarSalaAccion();     
    }//GEN-LAST:event_botonliberarActionPerformed
    
    private void botonnuevo1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_botonnuevo1ActionPerformed
     reservarSalaAccion();
    
    }//GEN-LAST:event_botonnuevo1ActionPerformed

    private void bgMousePressed(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_bgMousePressed
// Esto hace que al tocar el panel, la tabla pierda el foco y se limpie la selección visual
tblReservas.clearSelection(); 
this.requestFocusInWindow();        // TODO add your handling code here:
    }//GEN-LAST:event_bgMousePressed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel bg;
    private javax.swing.JButton botonliberar;
    private javax.swing.JButton botonnuevo1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lblDetalleSala1;
    private javax.swing.JLabel lblDetalleSala2;
    private javax.swing.JLabel lblDetalleSala3;
    private javax.swing.JLabel lblDetalleSala4;
    private javax.swing.JLabel lblDetalleSala5;
    private javax.swing.JLabel lblEstadoSala2;
    private javax.swing.JLabel lblEstadoSala3;
    private javax.swing.JLabel lblEstadoSala4;
    private javax.swing.JLabel lblEstadoSala5;
    private javax.swing.JLabel lblIconoSala1;
    private javax.swing.JLabel lblIconoSala2;
    private javax.swing.JLabel lblIconoSala3;
    private javax.swing.JLabel lblIconoSala4;
    private javax.swing.JLabel lblIconoSala5;
    private javax.swing.JLabel lblNombreSala1;
    private javax.swing.JLabel lblNombreSala2;
    private javax.swing.JLabel lblNombreSala3;
    private javax.swing.JLabel lblNombreSala4;
    private javax.swing.JLabel lblNombreSala5;
    private javax.swing.JLabel lblPuntoRojo;
    private javax.swing.JLabel lblTipoSala1;
    private javax.swing.JLabel lblTipoSala3;
    private javax.swing.JLabel lblTipoSala4;
    private javax.swing.JLabel lblTipoSala5;
    private javax.swing.JLabel lbleEstadoSala1;
    private javax.swing.JLabel paleta1;
    private javax.swing.JPanel pnSala5;
    private javax.swing.JPanel pnlEstadoSala1;
    private javax.swing.JPanel pnlEstadoSala2;
    private javax.swing.JPanel pnlEstadoSala3;
    private javax.swing.JPanel pnlEstadoSala4;
    private javax.swing.JPanel pnlEstadoSala5;
    private javax.swing.JPanel pnlSala1;
    private javax.swing.JPanel pnlSala2;
    private javax.swing.JPanel pnlSala3;
    private javax.swing.JPanel pnlSala4;
    private javax.swing.JPanel pnlSalas;
    private javax.swing.JScrollPane spReservas;
    private javax.swing.JTable tblReservas;
    private javax.swing.JLabel titulo5;
    private javax.swing.JLabel titulo7;
    // End of variables declaration//GEN-END:variables

    
}
