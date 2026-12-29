import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.DriverPropertyInfo;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.logging.Logger;

public final class ProdutosDAOTest {
    private ProdutosDAOTest() {
    }

    public static void main(String[] args) throws SQLException {
        FakeDriver driver = new FakeDriver();
        DriverManager.registerDriver(driver);
        try {
            ProdutosDTO produto = new ProdutosDTO();
            produto.setNome("Console de teste");
            produto.setValor(1250);
            produto.setStatus("A Venda");

            boolean salvo = new ProdutosDAO().cadastrarProduto(produto);
            verificar(salvo, "O DAO deve informar que a inserção foi concluída.");
            verificar("INSERT INTO produtos (nome, valor, status) VALUES (?, ?, ?)"
                    .equals(driver.sql), "A inserção deve usar parâmetros SQL.");
            verificar(driver.parametros.equals(List.of("Console de teste", 1250, "A Venda")),
                    "Os dados do produto devem ser enviados na ordem correta.");

            driver.parametros.clear();
            verificar(new ProdutosDAO().venderProduto(2),
                    "Uma alteração bem-sucedida deve confirmar a venda.");
            verificar("UPDATE produtos SET status = ? "
                    .concat("WHERE id = ? AND (status IS NULL OR status <> ?)")
                    .equals(driver.sql), "A venda deve atualizar somente produto ainda não vendido.");
            verificar(driver.parametros.equals(List.of("Vendido", 2, "Vendido")),
                    "A venda deve atualizar o status do ID informado.");
            try {
                new ProdutosDAO().venderProduto(0);
                throw new AssertionError("IDs inválidos devem ser rejeitados.");
            } catch (IllegalArgumentException esperado) {
                verificar(esperado.getMessage().contains("ID"),
                        "O erro de validação deve explicar o ID inválido.");
            }
            driver.updateCount = 0;
            verificar(!new ProdutosDAO().venderProduto(2),
                    "Uma linha não alterada não deve ser informada como venda concluída.");
            driver.updateCount = 1;

            List<ProdutosDTO> produtos = new ProdutosDAO().listarProdutos();
            verificar(produtos.size() == 2,
                    "A consulta deve retornar todos os produtos disponíveis.");
            verificar(produtos.get(0).getId() == 1
                            && "Console A".equals(produtos.get(0).getNome())
                            && produtos.get(1).getId() == 2
                            && "Vendido".equals(produtos.get(1).getStatus()),
                    "Os dados consultados devem preencher os DTOs.");
            verificar(driver.sql.contains("SELECT id, nome, valor, status FROM produtos"),
                    "A consulta deve ler as quatro colunas de produto.");
            driver.parametros.clear();
            List<ProdutosDTO> vendidos = new ProdutosDAO().listarProdutosVendidos();
            verificar(vendidos.size() == 1 && vendidos.get(0).getId() == 2
                            && "Vendido".equals(vendidos.get(0).getStatus()),
                    "A consulta de vendas deve retornar apenas produtos vendidos.");
            verificar(driver.sql.contains("WHERE status = ?")
                            && driver.parametros.equals(List.of("Vendido")),
                    "A listagem de vendas deve filtrar pelo status vendido.");
            driver.falharNaInsercao = true;
            try {
                new ProdutosDAO().cadastrarProduto(produto);
                throw new AssertionError("Falhas JDBC devem ser repassadas à interface.");
            } catch (SQLException esperado) {
                verificar("Falha simulada no banco.".equals(esperado.getMessage()),
                        "O erro JDBC original deve ser preservado.");
            }
            System.out.println("Testes do DAO (cadastro, venda, listagens e falha JDBC): aprovados.");
        } finally {
            DriverManager.deregisterDriver(driver);
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static Object proxy(Class<?> tipo, InvocationHandler handler) {
        return Proxy.newProxyInstance(tipo.getClassLoader(), new Class<?>[]{tipo}, handler);
    }

    private static final class FakeDriver implements Driver {
        private String sql;
        private final List<Object> parametros = new ArrayList<>();
        private boolean falharNaInsercao;
        private int updateCount = 1;

        @Override
        public Connection connect(String url, Properties info) {
            if (!acceptsURL(url)) {
                return null;
            }
            return (Connection) proxy(Connection.class, (instance, method, args) -> {
                if ("prepareStatement".equals(method.getName())) {
                    sql = (String) args[0];
                    return proxy(PreparedStatement.class, (statement, operation, values) -> {
                        if ("setString".equals(operation.getName())
                                || "setInt".equals(operation.getName())) {
                            int index = (Integer) values[0] - 1;
                            while (parametros.size() <= index) {
                                parametros.add(null);
                            }
                            parametros.set(index, values[1]);
                            return null;
                        }
                        if ("executeUpdate".equals(operation.getName())) {
                            if (falharNaInsercao) {
                                throw new SQLException("Falha simulada no banco.");
                            }
                            return updateCount;
                        }
                        if ("executeQuery".equals(operation.getName())) {
                            Object[][] rows = sql.contains("WHERE status = ?")
                                    ? new Object[][]{{2, "Console B", 200, "Vendido"}}
                                    : new Object[][]{
                                        {1, "Console A", 100, "A Venda"},
                                        {2, "Console B", 200, "Vendido"}
                                    };
                            int[] cursor = {-1};
                            return proxy(ResultSet.class, (resultset, action, parameters) -> {
                                if ("next".equals(action.getName())) {
                                    cursor[0]++;
                                    return cursor[0] < rows.length;
                                }
                                if ("getInt".equals(action.getName())
                                        || "getString".equals(action.getName())) {
                                    int column = switch ((String) parameters[0]) {
                                        case "id" -> 0;
                                        case "nome" -> 1;
                                        case "valor" -> 2;
                                        case "status" -> 3;
                                        default -> throw new SQLException("Coluna inesperada.");
                                    };
                                    return rows[cursor[0]][column];
                                }
                                return null;
                            });
                        }
                        return null;
                    });
                }
                return null;
            });
        }

        @Override
        public boolean acceptsURL(String url) {
            return url != null && url.startsWith("jdbc:mysql:");
        }

        @Override
        public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) {
            return new DriverPropertyInfo[0];
        }

        @Override
        public int getMajorVersion() {
            return 1;
        }

        @Override
        public int getMinorVersion() {
            return 0;
        }

        @Override
        public boolean jdbcCompliant() {
            return false;
        }

        @Override
        public Logger getParentLogger() {
            return Logger.getLogger("ProdutosDAOTest");
        }
    }
}
