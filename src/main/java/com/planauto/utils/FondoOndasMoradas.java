package com.planauto.utils;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

public class FondoOndasMoradas extends StackPane {

    private final Canvas canvas = new Canvas();
    private double fase = 0.0;

    // Velocidades lentas y pausadas (radianes por segundo)
    private final double[] velocidades = {0.26, 0.35, 0.44};
    private final double[] desfaseCapa = {0.0, 1.1, 2.2};

    // Alturas base, balance lateral y amplitud de arco ajustados para que la capa 0 no suba tanto
    private final double[] baseSuperior = {92.0, 96.0, 68.0};
    private final double[] baseInferior = {105.0, 122.0, 88.0};
    private final double[] amplitudArco = {15.0, 20.0, 18.0};
    private final double[] balanceLateral = {24.0, 30.0, 24.0};

    // Colores base de tu CSS (moradoPrincipal, moradoOscuro, moradoMedio, lilaClaro, lilaSuave)
    private static final Color LILA_SUAVE = Color.web("#ddd6fe");
    private static final Color LILA_CLARO = Color.web("#c4b5fd");
    private static final Color MORADO_MEDIO = Color.web("#8b5cf6");
    private static final Color MORADO_PRINCIPAL = Color.web("#7c3aed");
    private static final Color MORADO_OSCURO = Color.web("#5b21b6");

    // Arriba: tonos más claros/suaves (sombreado lila/morado claro)
    private final Color[] supColorA = {
            conAlpha(LILA_CLARO, 0.22),
            conAlpha(LILA_CLARO, 0.24),
            conAlpha(MORADO_MEDIO, 0.22)
    };
    private final Color[] supColorB = {
            conAlpha(LILA_SUAVE, 0.14),
            conAlpha(LILA_CLARO, 0.16),
            conAlpha(LILA_CLARO, 0.15)
    };

    // Abajo: tono de morado más fuerte y con más cuerpo
    private final Color[] infColorA = {
            conAlpha(MORADO_PRINCIPAL, 0.34),
            conAlpha(MORADO_PRINCIPAL, 0.42),
            conAlpha(MORADO_OSCURO, 0.50)
    };
    private final Color[] infColorB = {
            conAlpha(MORADO_MEDIO, 0.22),
            conAlpha(MORADO_PRINCIPAL, 0.28),
            conAlpha(MORADO_PRINCIPAL, 0.34)
    };

    public FondoOndasMoradas() {
        setStyle("-fx-background-color: linear-gradient(to bottom, #faf8ff, #ffffff 38%, #ffffff 62%, #f3ecff);");
        setMouseTransparent(true);

        canvas.setMouseTransparent(true);
        canvas.widthProperty().bind(widthProperty());
        canvas.heightProperty().bind(heightProperty());

        getChildren().add(canvas);

        canvas.widthProperty().addListener((obs, oldV, newV) -> dibujar());
        canvas.heightProperty().addListener((obs, oldV, newV) -> dibujar());

        AnimationTimer timer = new AnimationTimer() {
            private long ultimoNano = 0;

            @Override
            public void handle(long ahora) {
                if (ultimoNano == 0) {
                    ultimoNano = ahora;
                    return;
                }
                double deltaSegundos = (ahora - ultimoNano) / 1_000_000_000.0;
                deltaSegundos = Math.min(deltaSegundos, 0.05);
                ultimoNano = ahora;

                fase += deltaSegundos;
                dibujar();
            }
        };
        timer.start();
    }

    private static Color conAlpha(Color color, double alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private void dibujar() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        double escalaY = Math.max(0.75, Math.min(1.3, h / 800.0));

        for (int i = 0; i < 3; i++) {
            double angulo = fase * velocidades[i] + desfaseCapa[i];
            double balance = Math.sin(angulo);
            double ondaArco = Math.cos(angulo);

            // --- ZONA SUPERIOR (más clara y suave) ---
            double yBaseSup = baseSuperior[i] * escalaY;
            double ladSup = balanceLateral[i] * escalaY;
            double arcSup = amplitudArco[i] * escalaY;

            double ySupIzq = Math.max(12, yBaseSup - balance * ladSup);
            double ySupDer = Math.max(12, yBaseSup + balance * ladSup);

            double cp1xSup = w * 0.33;
            double cp1ySup = Math.max(10, yBaseSup + ondaArco * arcSup - balance * (ladSup * 0.45));

            double cp2xSup = w * 0.67;
            double cp2ySup = Math.max(10, yBaseSup - ondaArco * arcSup + balance * (ladSup * 0.45));

            LinearGradient gradSup = new LinearGradient(
                    0, 0, w, yBaseSup + ladSup,
                    false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, supColorA[i]),
                    new Stop(0.55, supColorB[i]),
                    new Stop(1.0, supColorA[i])
            );

            gc.setFill(gradSup);
            gc.beginPath();
            gc.moveTo(0, 0);
            gc.lineTo(w, 0);
            gc.lineTo(w, ySupDer);
            gc.bezierCurveTo(cp2xSup, cp2ySup, cp1xSup, cp1ySup, 0, ySupIzq);
            gc.closePath();
            gc.fill();

            // --- ZONA INFERIOR (morado más fuerte y paralelo inverso) ---
            double yBaseInf = baseInferior[i] * escalaY;
            double ladInf = balanceLateral[i] * escalaY;
            double arcInf = amplitudArco[i] * escalaY;

            double yInfIzq = Math.min(h - 12, h - (yBaseInf + balance * ladInf));
            double yInfDer = Math.min(h - 12, h - (yBaseInf - balance * ladInf));

            double cp1xInf = w * 0.33;
            double cp1yInf = Math.min(h - 10, h - (yBaseInf - ondaArco * arcInf + balance * (ladInf * 0.45)));

            double cp2xInf = w * 0.67;
            double cp2yInf = Math.min(h - 10, h - (yBaseInf + ondaArco * arcInf - balance * (ladInf * 0.45)));

            LinearGradient gradInf = new LinearGradient(
                    0, h - yBaseInf - ladInf, w, h,
                    false, CycleMethod.NO_CYCLE,
                    new Stop(0.0, infColorA[i]),
                    new Stop(0.5, infColorB[i]),
                    new Stop(1.0, infColorA[i])
            );

            gc.setFill(gradInf);
            gc.beginPath();
            gc.moveTo(0, h);
            gc.lineTo(w, h);
            gc.lineTo(w, yInfDer);
            gc.bezierCurveTo(cp2xInf, cp2yInf, cp1xInf, cp1yInf, 0, yInfIzq);
            gc.closePath();
            gc.fill();
        }
    }
}