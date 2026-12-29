import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class vendasVIEW extends JFrame {
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nome", "Valor", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public vendasVIEW() {
        setTitle("Produtos Vendidos");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(12, 12));
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        JButton voltar = new JButton("Voltar");
        voltar.addActionListener(event -> dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.add(voltar);
        add(footer, BorderLayout.SOUTH);

        setSize(560, 360);
        setLocationRelativeTo(null);
        carregarProdutosVendidos();
    }

    private void carregarProdutosVendidos() {
        try {
            List<ProdutosDTO> produtos = new ProdutosDAO().listarProdutosVendidos();
            model.setRowCount(0);
            for (ProdutosDTO produto : produtos) {
                model.addRow(new Object[]{
                    produto.getId(),
                    produto.getNome(),
                    produto.getValor(),
                    produto.getStatus()
                });
            }
        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(this,
                    "Não foi possível carregar os produtos vendidos.\n"
                            + erro.getMessage(),
                    "Falha na consulta de vendas", JOptionPane.ERROR_MESSAGE);
        }
    }
}
