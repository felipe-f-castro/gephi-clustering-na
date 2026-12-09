package org.gephiplugins.clusteringna;

import org.gephi.statistics.spi.Statistics;
import org.gephi.statistics.spi.StatisticsBuilder;

public final class ClusteringNABuilder implements StatisticsBuilder {
    @Override
    public Statistics getStatistics() {
        return new ClusteringNAStatistics();
    }

    @Override
    public Class<? extends Statistics> getStatisticsClass() {
        return ClusteringNAStatistics.class;
    }

    @Override
    public String getName() {
        return ClusteringNAStatistics.NAME;
    }
}
