package org.gephiplugins.clusteringna;

import javax.swing.JPanel;
import org.gephi.statistics.spi.Statistics;
import org.gephi.statistics.spi.StatisticsUI;

public final class ClusteringNAUI implements StatisticsUI {
    // Gephi 0.10 asks the task's worker for a result without passing the task.
    private static final ThreadLocal<String> completedAverage = new ThreadLocal<>();

    static void recordCompletedAverage(String average) {
        completedAverage.set(average);
    }

    @Override
    public JPanel getSettingsPanel() {
        return null;
    }

    @Override
    public void setup(Statistics statistics) {
    }

    @Override
    public void unsetup() {
        completedAverage.remove();
    }

    @Override
    public Class<? extends Statistics> getStatisticsClass() {
        return ClusteringNAStatistics.class;
    }

    @Override
    @Deprecated
    public String getValue() {
        String average = completedAverage.get();
        return average == null ? "" : average;
    }

    // Gephi 0.11.3+ supplies the completed task directly.
    public String getValue(Statistics statistics) {
        return ((ClusteringNAStatistics) statistics).averageLabel();
    }

    @Override
    public String getDisplayName() {
        return ClusteringNAStatistics.NAME;
    }

    @Override
    public String getShortDescription() {
        return "Calcula o coeficiente local no grafo visível e exibe NA para nós com menos de dois vizinhos distintos.";
    }

    @Override
    public String getCategory() {
        return CATEGORY_NODE_OVERVIEW;
    }

    @Override
    public int getPosition() {
        return 301;
    }
}
