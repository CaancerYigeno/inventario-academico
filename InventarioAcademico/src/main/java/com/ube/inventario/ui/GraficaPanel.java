package com.ube.inventario.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Panel personalizado que dibuja un grafico de barras con Graphics2D.
 * Muestra el total de unidades por categoria. No usa librerias externas.
 */
public class GraficaPanel extends JPanel {

    private Map<String, Integer> datos = new LinkedHashMap<>();

    public GraficaPanel() {
        setPreferredSize(new Dimension(560, 320));
        setBackground(Color.WHITE);
    }

    /** Actualiza los datos y repinta. */
    public void setDatos(Map<String, Integer> datos) {
        this.datos = (datos != null) ? datos : new LinkedHashMap<>();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        int ancho = getWidth();
        int alto = getHeight();
        int margenIzq = 50, margenInf = 70, margenSup = 40, margenDer = 20;
        int areaAncho = ancho - margenIzq - margenDer;
        int areaAlto = alto - margenSup - margenInf;

        // Titulo
        g2.setColor(new Color(31, 78, 121));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Unidades por categoria", margenIzq, 24);

        if (datos.isEmpty()) {
            g2.setColor(Color.GRAY);
            g2.drawString("Sin datos para mostrar.", margenIzq, alto / 2);
            return;
        }

        // Valor maximo para escalar las barras (decision sobre el eje Y)
        int maximo = 1;
        for (int v : datos.values()) {
            if (v > maximo) {
                maximo = v;
            }
        }

        // Eje Y y X
        g2.setColor(Color.DARK_GRAY);
        g2.drawLine(margenIzq, margenSup, margenIzq, margenSup + areaAlto);
        g2.drawLine(margenIzq, margenSup + areaAlto, margenIzq + areaAncho, margenSup + areaAlto);

        // Dibujo de barras (un ciclo for sobre los datos)
        int n = datos.size();
        int espacio = areaAncho / n;
        int anchoBarra = (int) (espacio * 0.6);
        Color[] paleta = {
            new Color(31, 119, 180), new Color(44, 160, 44),
            new Color(255, 127, 14), new Color(148, 103, 189),
            new Color(214, 39, 40), new Color(23, 190, 207)
        };

        int i = 0;
        for (Map.Entry<String, Integer> e : datos.entrySet()) {
            int valor = e.getValue();
            int altoBarra = (int) ((double) valor / maximo * areaAlto);
            int x = margenIzq + i * espacio + (espacio - anchoBarra) / 2;
            int y = margenSup + areaAlto - altoBarra;

            g2.setColor(paleta[i % paleta.length]);
            g2.fillRect(x, y, anchoBarra, altoBarra);

            // Valor encima de la barra
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2.drawString(String.valueOf(valor), x + anchoBarra / 2 - 6, y - 4);

            // Etiqueta de la categoria (recortada si es muy larga)
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            String etiqueta = e.getKey();
            if (etiqueta.length() > 12) {
                etiqueta = etiqueta.substring(0, 11) + ".";
            }
            g2.drawString(etiqueta, x - 4, margenSup + areaAlto + 16);
            i++;
        }
    }
}
