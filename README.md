# ClassicModels Database Analytics Web Application

Ứng dụng web tổng hợp với **Spring Boot REST API** backend + **Streamlit Dashboard** frontend cho cơ sở dữ liệu ClassicModels.

##  Tính Năng

### Backend (Spring Boot REST API)
- **Tìm kiếm** theo khách hàng, sản phẩm, đơn hàng
-  **Thống kê bán hàng** theo khách hàng, sản phẩm, thời gian
-  **Báo cáo hàng tháng** - xu hướng doanh thu
-  **Top khách hàng & sản phẩm** - sắp xếp theo doanh số
-  **Lọc theo ngày tháng** - truy vấn theo khoảng thời gian
-  **CRUD operations** - quản lý khách hàng, sản phẩm, đơn hàng
-  **Swagger/OpenAPI** - tài liệu API tương tác

### Frontend (Streamlit Dashboard)
-  **Biểu đồ interative** - Plotly charts
-  **Pivot tables** - phân tích dữ liệu theo nhiều chiều
-  **Bảng thống kê** - hiển thị dữ liệu chi tiết
-  **Xuất dữ liệu** - CSV, Excel
-  **Tìm kiếm & lọc** - bộ lọc nâng cao
-  **Lọc theo quốc gia, sản phẩm** - phân tích địa phương

##  Cài Đặt & Chạy

### Yêu Cầu
- Docker & Docker Compose
- Hoặc: Java 17+, MySQL 8.0+, Python 3.11+

### Cách 1: Docker Compose (Được Khuyên Dùng)

```bash
# Clone/Download project
cd classicmodel-web

# Chạy all services
docker compose up -d

# Xem logs
docker compose logs -f
```

**Truy cập ứng dụng:**
-  **Frontend (Streamlit)**: http://localhost:8501
-  **Backend API**: http://localhost:8080/api
-  **API Docs (Swagger)**: http://localhost:8080/api/swagger-ui.html
-  **MySQL**: localhost:3306

### Cách 2: Chạy Cục Bộ

#### Backend (Spring Boot)
```bash
# Cài đặt dependencies
mvn clean install

# Cấu hình database
# Chỉnh sửa src/main/resources/application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/classicmodels

# Chạy
mvn spring-boot:run
```

#### Frontend (Streamlit)
```bash
# Cài đặt dependencies
pip install -r requirements.txt

# Chạy
streamlit run app.py
```

#### Database (MySQL)
```bash
# Khởi động MySQL
mysql -u root -p < db/init/01-classicmodels.sql
```

##  Cấu Trúc Project

```
classicmodel-web/
├── src/main/
│   ├── java/com/classicmodels/
│   │   ├── entity/           # JPA Entities
│   │   ├── repository/       # Data Access Layer
│   │   ├── service/          # Business Logic
│   │   ├── controller/       # REST APIs
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── config/           # Configuration
│   │   └── ClassicModelsApplication.java
│   └── resources/
│       └── application.properties
│
├── db/
│   └── init/
│       └── 01-classicmodels.sql  # Database initialization
│
├── app.py                         # Streamlit Frontend
├── db.py                          # Database connection module
├── requirements.txt               # Python dependencies
│
├── Dockerfile.backend             # Spring Boot Docker image
├── Dockerfile.streamlit           # Streamlit Docker image
├── docker-compose.yml             # Docker Compose configuration
│
├── pom.xml                        # Maven configuration
├── README.md                      # This file
├── SETUP_GUIDE.md                 # Detailed setup guide
├── .env.example                   # Environment template
├── .gitignore                     # Git ignore rules
└── application.properties.example # App config template
```

##  API Endpoints

### Backend (http://localhost:8080/api)

**Thống kê và Báo cáo**
```bash
GET /api/reports/customer-statistics      # Thống kê bán hàng theo khách hàng
GET /api/reports/product-statistics       # Thống kê bán hàng theo sản phẩm
GET /api/reports/monthly-sales            # Báo cáo bán hàng hàng tháng
GET /api/reports/top-customers?limit=10   # Top 10 khách hàng
GET /api/reports/top-products?limit=10    # Top 10 sản phẩm
```

**Tìm Kiếm**
```bash
GET /api/search/customers/by-name?customerName=...
GET /api/search/customers/by-country?country=USA
GET /api/search/products/available
GET /api/search/orders/by-date-range?startDate=2023-01-01&endDate=2023-12-31
```

**CRUD Khách Hàng**
```bash
GET    /api/customers              # Danh sách tất cả
GET    /api/customers/{id}         # Lấy chi tiết
POST   /api/customers              # Tạo mới
PUT    /api/customers/{id}         # Cập nhật
DELETE /api/customers/{id}         # Xóa
```

**Sản Phẩm & Đơn Hàng**
```bash
GET    /api/products              # Danh sách sản phẩm
GET    /api/orders                # Danh sách đơn hàng
# ... Tương tự với CRUD operations
```

##  Ví Dụ Sử Dụng

### Lấy Top 10 Khách Hàng Theo Doanh Số
```bash
curl "http://localhost:8080/api/reports/top-customers?limit=10"
```

**Response:**
```json
[
  {
    "customerName": "Euro+Shopping Channel",
    "orderCount": 26,
    "totalAmount": 715738.68,
    "averageOrderValue": 27528.41
  },
  ...
]
```

### Tìm Kiếm Đơn Hàng Trong Khoảng Thời Gian
```bash
curl "http://localhost:8080/api/search/orders/by-date-range?startDate=2023-01-01&endDate=2023-12-31"
```

### Tìm Khách Hàng Theo Quốc Gia
```bash
curl "http://localhost:8080/api/search/customers/by-country?country=USA"
```

##  Công Nghệ Sử Dụng

| Layer | Công Nghệ | Phiên Bản |
|-------|----------|---------|
| **Backend** | Spring Boot | 3.1.0 |
| **ORM** | Hibernate JPA | 6.2.2 |
| **Database** | MySQL | 8.0 |
| **API Docs** | Springdoc OpenAPI | 2.0.2 |
| **Frontend** | Streamlit | Latest |
| **Visualization** | Plotly | Latest |
| **Container** | Docker | Latest |
| **Build** | Maven | 3.8.7 |
| **Language** | Java 17 + Python 3.11 | - |

##  Schema Cơ Sở Dữ Liệu

- **customers** - Thông tin khách hàng
- **products** - Danh sách sản phẩm
- **orders** - Đơn hàng
- **orderdetails** - Chi tiết dòng đơn
- **payments** - Thanh toán
- **employees** - Nhân viên
- **offices** - Văn phòng
- **productlines** - Dòng sản phẩm

##  Troubleshooting

**Port 8080/8501 already in use**
```bash
docker compose down
docker compose up -d
```

**Database connection error**
- Kiểm tra MySQL container: `docker compose logs db`
- Verify credentials trong `docker-compose.yml`

**Streamlit connection error**
- Chờ database startup
- Xem logs: `docker compose logs frontend`

---

**Đóng gói cho GitHub:**
```bash
git init
git add .
git commit -m "Initial commit"
git remote add origin https://github.com/yourusername/classicmodels.git
git push -u origin main
```
