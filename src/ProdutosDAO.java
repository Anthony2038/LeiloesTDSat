/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author Adm
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ProdutosDAO {

    public boolean cadastrarProduto(ProdutosDTO produto) throws SQLException {
        String sql = "INSERT INTO produtos (nome, valor, status) VALUES (?, ?, ?)";
        try (Connection connection = new conectaDAO().connectDB();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, produto.getNome());
            statement.setInt(2, produto.getValor());
            statement.setString(3, produto.getStatus());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean venderProduto(int id) throws SQLException {
        if (id <= 0) {
            throw new IllegalArgumentException("Informe um ID de produto válido.");
        }

        String sql = "UPDATE produtos SET status = ? "
                + "WHERE id = ? AND (status IS NULL OR status <> ?)";
        try (Connection connection = new conectaDAO().connectDB();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "Vendido");
            statement.setInt(2, id);
            statement.setString(3, "Vendido");
            return statement.executeUpdate() == 1;
        }
    }

    public ArrayList<ProdutosDTO> listarProdutos() throws SQLException {
        String sql = "SELECT id, nome, valor, status FROM produtos ORDER BY id";
        ArrayList<ProdutosDTO> produtos = new ArrayList<>();
        try (Connection connection = new conectaDAO().connectDB();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultset = statement.executeQuery()) {
            while (resultset.next()) {
                ProdutosDTO produto = new ProdutosDTO();
                produto.setId(resultset.getInt("id"));
                produto.setNome(resultset.getString("nome"));
                produto.setValor(resultset.getInt("valor"));
                produto.setStatus(resultset.getString("status"));
                produtos.add(produto);
            }
        }
        return produtos;
    }
}

