package service;

import model.Food;
import dao.FoodDAO;
import exception.*;

import java.util.List;

// Service xử lý logic liên quan đến thực phẩm
public class FoodService {
    private FoodDAO foodDAO = new FoodDAO();

   // Thêm thực phẩm mới
    public void addFood(String foodName, String description, double price, int stock)
            throws ValidationException, DatabaseException {

        if (foodName == null || foodName.trim().isEmpty()) {
            throw new ValidationException("Tên thực phẩm không được để trống!");
        }

        if (price <= 0) {
            throw new ValidationException("Giá phải lớn hơn 0!");
        }

        if (stock < 0) {
            throw new ValidationException("Số lượng không được âm!");
        }

        Food food = new Food(foodName, description, price, stock);
        foodDAO.addFood(food);
    }

   // Lấy thực phẩm theo ID
    public Food getFoodById(int foodId) throws DatabaseException, ResourceNotFoundException {
        return foodDAO.getFoodById(foodId);
    }

    // Lấy tất cả thực phẩm
    public List<Food> getAllFoods() throws DatabaseException {
        return foodDAO.getAllFoods();
    }

    // Lấy thực phẩm có sẵn (AVAILABLE)
    public List<Food> getAvailableFoods() throws DatabaseException {
        return foodDAO.getAvailableFoods();
    }

    // Cập nhật thông tin thực phẩm
    public void updateFood(int foodId, String foodName, String description, double price, int stock)
            throws ValidationException, DatabaseException, ResourceNotFoundException {

        if (foodName == null || foodName.trim().isEmpty()) {
            throw new ValidationException("Tên thực phẩm không được để trống!");
        }

        if (price <= 0) {
            throw new ValidationException("Giá phải lớn hơn 0!");
        }

        if (stock < 0) {
            throw new ValidationException("Số lượng không được âm!");
        }

        Food food = foodDAO.getFoodById(foodId);
        food.setFoodName(foodName);
        food.setDescription(description);
        food.setPrice(price);
        food.setStock(stock);
        foodDAO.updateFood(food);
    }

   // Xóa thực phẩm
    public void deleteFood(int foodId) throws DatabaseException {
        foodDAO.deleteFood(foodId);
    }

  // Kiểm tra tồn kho trước khi đặt hàng
    public boolean hasEnoughStock(int foodId, int quantity)
            throws DatabaseException, ResourceNotFoundException {
        Food food = foodDAO.getFoodById(foodId);
        return food.getStock() >= quantity;
    }

  // G
    public void decreaseStock(int foodId, int quantity)
            throws DatabaseException, InsufficientStockException, ResourceNotFoundException {

        Food food = foodDAO.getFoodById(foodId);

        if (food.getStock() < quantity) {
            throw new InsufficientStockException("Hàng không đủ! Hiện có: " + food.getStock());
        }

        foodDAO.decreaseStock(foodId, quantity);
    }
}
