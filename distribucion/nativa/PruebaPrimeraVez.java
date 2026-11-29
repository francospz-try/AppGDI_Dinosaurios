import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.Window;
import java.util.concurrent.Callable;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPasswordField;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;

import sermed.comprobantes.distribucion.InicioNativo;

/**
 * Recorre la primera ejecución con la interfaz real: primero la contraseña, sin nada
 * que la tape ni quede detrás; después, el aviso «Preparando…» siempre visible hasta que
 * abre la ventana principal. Necesita pantalla (en la CI, xvfb-run).
 *
 * <p>Uso: {@code java -cp <paquete>/inicio.jar:<paquete>/app.jar PruebaPrimeraVez.java <paquete>},
 * con XDG_DATA_HOME en una carpeta vacía.
 */
public final class PruebaPrimeraVez {
    public static void main(String[] args) throws Exception {
        new Thread(() -> InicioNativo.main(new String[]{args[0]}), "appgdi").start();

        Window pregunta = esperar("la pregunta de la contraseña", () -> dialogo("Primera ejecución de AppGDI"));
        comprobar("el aviso no se muestra mientras se pregunta la contraseña", aviso() == null);
        pulsar(pregunta, 0);

        Window nueva = esperar("el diálogo de la contraseña", () -> dialogo("Nueva contraseña de gdi_app"));
        JPasswordField campo = buscar(nueva, JPasswordField.class);
        comprobar("el campo de la contraseña recibe el foco", enfocado(nueva, campo));
        SwingUtilities.invokeAndWait(() -> campo.setText("corta"));
        pulsar(nueva, 0);
        Window rechazo = esperar("el rechazo de una contraseña corta", () -> dialogo("Mensaje", "Message"));
        pulsar(rechazo, 0);

        Window otra = esperar("otra vez el diálogo de la contraseña", () -> dialogo("Nueva contraseña de gdi_app"));
        JPasswordField segundo = buscar(otra, JPasswordField.class);
        SwingUtilities.invokeAndWait(() -> segundo.setText("ClaveDePrueba_2026"));
        pulsar(otra, 0);

        Window aviso = esperar("el aviso después de la contraseña", PruebaPrimeraVez::aviso);
        comprobar("el aviso queda por encima de las demás ventanas", aviso.isAlwaysOnTop());
        esperar("la ventana principal", () -> {
            for (Window ventana : Window.getWindows()) {
                if (ventana instanceof Frame && ventana.isShowing()) {
                    return ventana;
                }
            }
            return null;
        });
        comprobar("el aviso se cierra al abrir la ventana principal", aviso() == null);
        System.exit(0);
    }

    private static Window aviso() {
        for (Window ventana : Window.getWindows()) {
            if (ventana instanceof JWindow && ventana.isShowing() && ventana.getOwnedWindows().length == 0
                    && buscar(ventana, javax.swing.JLabel.class) != null) {
                return ventana;
            }
        }
        return null;
    }

    private static Window dialogo(String... titulos) {
        for (Window ventana : Window.getWindows()) {
            if (ventana instanceof JDialog dialogo && dialogo.isShowing()
                    && java.util.List.of(titulos).contains(dialogo.getTitle())) {
                return ventana;
            }
        }
        return null;
    }

    /** El foco llega en eventos posteriores a mostrar el diálogo; se espera un momento. */
    private static boolean enfocado(Window ventana, Component campo) throws Exception {
        for (int i = 0; i < 20 && ventana.getMostRecentFocusOwner() != campo; i++) {
            Thread.sleep(100);
        }
        return ventana.getMostRecentFocusOwner() == campo;
    }

    private static <T> T buscar(Container raiz, Class<T> tipo) {
        for (Component componente : raiz.getComponents()) {
            if (tipo.isInstance(componente)) {
                return tipo.cast(componente);
            }
            if (componente instanceof Container interno) {
                T hallado = buscar(interno, tipo);
                if (hallado != null) {
                    return hallado;
                }
            }
        }
        return null;
    }

    /** Pulsa el botón de respuesta por su posición: 0 es Sí o Aceptar, según el diálogo. */
    private static void pulsar(Window ventana, int posicion) throws Exception {
        var botones = new java.util.ArrayList<JButton>();
        reunir(ventana, botones);
        SwingUtilities.invokeLater(() -> botones.get(posicion).doClick());
        for (int i = 0; i < 100 && ventana.isShowing(); i++) {
            Thread.sleep(50);
        }
    }

    private static void reunir(Container raiz, java.util.List<JButton> botones) {
        for (Component componente : raiz.getComponents()) {
            if (componente instanceof JButton boton) {
                botones.add(boton);
            } else if (componente instanceof Container interno) {
                reunir(interno, botones);
            }
        }
    }

    private static Window esperar(String que, Callable<Window> buscar) throws Exception {
        for (int i = 0; i < 1200; i++) {
            Window ventana = buscar.call();
            if (ventana != null) {
                System.out.println("[PASA]  aparece " + que);
                return ventana;
            }
            Thread.sleep(100);
        }
        comprobar("aparece " + que, false);
        return null;
    }

    private static void comprobar(String que, boolean cumple) {
        System.out.println((cumple ? "[PASA]  " : "[FALLA] ") + que);
        if (!cumple) {
            System.exit(1);
        }
    }
}
