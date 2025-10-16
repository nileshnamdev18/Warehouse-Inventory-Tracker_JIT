# Contributing to Warehouse Inventory Tracker

Thank you for your interest in contributing to this project!

## How to Contribute

### Reporting Bugs
- Use the GitHub Issues tab to report bugs
- Describe the bug in detail with steps to reproduce
- Include your Java version and operating system

### Suggesting Enhancements
- Open an issue with the "enhancement" label
- Clearly describe the feature and its benefits
- Provide examples of how it would work

### Pull Requests

1. **Fork the repository**
   ```bash
   git fork https://github.com/YOUR_USERNAME/warehouse-inventory-tracker
   ```

2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make your changes**
   - Follow the existing code style
   - Maintain proper encapsulation and OOP principles
   - Add comments for complex logic
   - Ensure thread safety where applicable

4. **Test your changes**
   ```bash
   javac *.java
   java WarehouseInventorySystem
   ```

5. **Commit your changes**
   ```bash
   git add .
   git commit -m "Add: description of your changes"
   ```

6. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **Open a Pull Request**
   - Provide a clear description of changes
   - Reference any related issues

## Code Style Guidelines

- Use meaningful variable and method names
- Follow Java naming conventions:
  - Classes: PascalCase (e.g., `Product`, `WarehouseManager`)
  - Methods: camelCase (e.g., `addProduct`, `receiveShipment`)
  - Constants: UPPER_SNAKE_CASE (e.g., `MAX_QUANTITY`)
- Add JavaDoc comments for public methods
- Keep methods focused and concise (Single Responsibility)
- Maintain thread safety in concurrent operations

## Testing

- Test all new features thoroughly
- Include edge cases and error scenarios
- Verify thread safety for concurrent operations

## Questions?

Feel free to open an issue for any questions or clarifications!
