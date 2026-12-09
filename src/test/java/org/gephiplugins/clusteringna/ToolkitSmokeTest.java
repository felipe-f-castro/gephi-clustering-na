package org.gephiplugins.clusteringna;

import java.util.Objects;
import org.gephi.graph.api.Column;
import org.gephi.graph.api.Edge;
import org.gephi.graph.api.GraphController;
import org.gephi.graph.api.GraphModel;
import org.gephi.graph.api.GraphView;
import org.gephi.graph.api.Node;
import org.gephi.graph.api.Subgraph;
import org.gephi.project.api.ProjectController;
import org.gephi.statistics.api.StatisticsController;
import org.gephi.statistics.spi.Statistics;
import org.gephi.statistics.spi.StatisticsBuilder;
import org.gephi.statistics.spi.StatisticsUI;
import org.openide.util.Lookup;

/** Exercises the installed service entries and the same controller that runs statistics in Gephi. */
public final class ToolkitSmokeTest {
    private final StatisticsUI ui = Lookup.getDefault().lookupAll(StatisticsUI.class).stream()
            .filter(entry -> entry.getDisplayName().equals("Clustering Coefficient (NA)"))
            .findFirst().orElseThrow();
    private final StatisticsController controller = Lookup.getDefault().lookup(StatisticsController.class);
    private final StatisticsBuilder builder = Objects.requireNonNull(controller.getBuilder(ui.getStatisticsClass()));

    public static void main(String[] args) {
        ToolkitSmokeTest test = new ToolkitSmokeTest();
        test.undirectedNetwork();
        test.directedNetwork();
        test.mixedNetwork();
        System.out.println("Gephi integration OK: service discovery, report, local coefficients, recalculation, and filters.");
    }

    private GraphModel newNetwork() {
        Lookup.getDefault().lookup(ProjectController.class).newProject();
        return Lookup.getDefault().lookup(GraphController.class).getGraphModel();
    }

    private Statistics run() {
        Statistics stat = builder.getStatistics();
        controller.execute(stat);
        String stored = controller.getModel().getReport(stat.getClass());
        if (stored == null || !stored.contains("Clustering Coefficient (NA)")) {
            throw new AssertionError("Missing report in the statistics model");
        }
        return stat;
    }

    private static Node addNode(GraphModel model, String id) {
        Node node = model.factory().newNode(id);
        model.getGraph().addNode(node);
        return node;
    }

    private static Edge connect(GraphModel model, Node source, Node target, boolean directed) {
        Edge edge = model.factory().newEdge(source, target, directed);
        if (!model.getGraph().addEdge(edge)) {
            throw new AssertionError("Unable to create test edge");
        }
        return edge;
    }

    private static void checkValues(Node node, Double expected, String text) {
        Object numeric = node.getAttribute("clustering_na_numeric");
        Object display = node.getAttribute("clustering_na_display");
        if (!Objects.equals(numeric, expected) || !Objects.equals(display, text)) {
            throw new AssertionError(node.getId() + ": expected " + expected + "/" + text
                    + " but got " + numeric + "/" + display);
        }
    }

    private void undirectedNetwork() {
        GraphModel model = newNetwork();
        Node a = addNode(model, "a");
        Node b = addNode(model, "b");
        Node c = addNode(model, "c");
        Node leaf = addNode(model, "leaf");
        Node iso = addNode(model, "isolated");
        Column original = model.getNodeTable().addColumn("clustering", "Native", Double.class, 0.0);
        a.setAttribute(original, 0.8);
        Edge ab = connect(model, a, b, false);
        Edge bc = connect(model, b, c, false);
        connect(model, a, c, false);
        connect(model, a, leaf, false);
        connect(model, iso, iso, false);

        run();
        checkValues(a, 1.0 / 3, Double.toString(1.0 / 3));
        checkValues(b, 1.0, "1.0");
        checkValues(leaf, null, "NA");
        checkValues(iso, null, "NA");
        model.getGraph().removeEdge(bc);
        run();
        checkValues(a, 0.0, "0.0");
        checkValues(b, null, "NA");
        checkValues(c, null, "NA");

        GraphView filtered = model.createView();
        Subgraph selected = model.getGraph(filtered);
        selected.addNode(a);
        selected.addNode(b);
        selected.addEdge(ab);
        GraphView previous = model.getVisibleView();
        model.setVisibleView(filtered);
        Statistics filteredRun = run();
        checkValues(a, null, "NA");
        checkValues(leaf, null, null);
        if (!filteredRun.getReport().contains("médio: NA")) {
            throw new AssertionError("All-undefined average should be NA");
        }
        model.setVisibleView(previous);
        model.destroyView(filtered);
        run();
        checkValues(a, 0.0, "0.0");
        checkValues(leaf, null, "NA");
        if (!Double.valueOf(0.8).equals(a.getAttribute(original))) {
            throw new AssertionError("Native column changed");
        }
    }

    private void directedNetwork() {
        GraphModel model = newNetwork();
        Node a = addNode(model, "a");
        Node b = addNode(model, "b");
        Node c = addNode(model, "c");
        connect(model, a, b, true);
        connect(model, b, a, true);
        connect(model, b, c, true);
        run();
        checkValues(a, null, "NA");
        checkValues(b, 0.0, "0.0");
        connect(model, c, a, true);
        run();
        checkValues(a, 0.5, "0.5");
        checkValues(b, 0.5, "0.5");
        checkValues(c, 1.0, "1.0");
    }

    private void mixedNetwork() {
        GraphModel model = newNetwork();
        Node a = addNode(model, "a");
        Node b = addNode(model, "b");
        Node c = addNode(model, "c");
        connect(model, a, b, true);
        connect(model, a, c, true);
        connect(model, b, c, false);
        run();
        checkValues(a, 1.0, "1.0");
        checkValues(b, 0.5, "0.5");
    }
}
