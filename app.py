from io import BytesIO

import pandas as pd
import plotly.express as px
import streamlit as st

from db import get_date_bounds, get_engine, load_sales_data


st.set_page_config(page_title="ClassicModels Analytics", layout="wide")
st.title("ClassicModels Analytics Dashboard")
st.caption("Thong ke theo thoi gian, khach hang, mat hang + pivot + chart + report + search")


@st.cache_data
def to_csv_bytes(df: pd.DataFrame) -> bytes:
    return df.to_csv(index=False).encode("utf-8")


@st.cache_data
def to_excel_bytes(df: pd.DataFrame) -> bytes:
    out = BytesIO()
    with pd.ExcelWriter(out, engine="openpyxl") as writer:
        df.to_excel(writer, index=False, sheet_name="report")
    return out.getvalue()


def apply_filters(df: pd.DataFrame) -> pd.DataFrame:
    st.sidebar.header("Bo loc")

    countries = sorted(df["country"].dropna().unique().tolist())
    product_lines = sorted(df["productLine"].dropna().unique().tolist())
    statuses = sorted(df["status"].dropna().unique().tolist())

    selected_countries = st.sidebar.multiselect("Quoc gia", countries)
    selected_lines = st.sidebar.multiselect("Dong san pham", product_lines)
    selected_status = st.sidebar.multiselect("Trang thai don", statuses, default=["Shipped"] if "Shipped" in statuses else statuses)
    search_text = st.sidebar.text_input("Tim kiem (khach hang, ma/ten SP, order)").strip()

    filtered = df.copy()

    if selected_countries:
        filtered = filtered[filtered["country"].isin(selected_countries)]

    if selected_lines:
        filtered = filtered[filtered["productLine"].isin(selected_lines)]

    if selected_status:
        filtered = filtered[filtered["status"].isin(selected_status)]

    if search_text:
        search_text = search_text.lower()
        search_mask = (
            filtered["customerName"].str.lower().str.contains(search_text, na=False)
            | filtered["productName"].str.lower().str.contains(search_text, na=False)
            | filtered["productCode"].str.lower().str.contains(search_text, na=False)
            | filtered["orderNumber"].astype(str).str.contains(search_text, na=False)
        )
        filtered = filtered[search_mask]

    return filtered


def render_overview(df: pd.DataFrame) -> None:
    total_revenue = float(df["lineTotal"].sum())
    total_orders = int(df["orderNumber"].nunique())
    total_customers = int(df["customerNumber"].nunique())
    total_items = int(df["productCode"].nunique())

    c1, c2, c3, c4 = st.columns(4)
    c1.metric("Tong doanh thu", f"${total_revenue:,.2f}")
    c2.metric("So don hang", f"{total_orders:,}")
    c3.metric("So khach hang", f"{total_customers:,}")
    c4.metric("So mat hang", f"{total_items:,}")

    by_month = (
        df.assign(month=df["orderDate"].dt.to_period("M").dt.to_timestamp())
        .groupby("month", as_index=False)["lineTotal"]
        .sum()
        .sort_values("month")
    )
    fig_month = px.line(by_month, x="month", y="lineTotal", markers=True, title="Doanh thu theo thang")
    st.plotly_chart(fig_month, use_container_width=True)

    c5, c6 = st.columns(2)

    top_customers = (
        df.groupby("customerName", as_index=False)["lineTotal"]
        .sum()
        .sort_values("lineTotal", ascending=False)
        .head(10)
    )
    fig_customer = px.bar(top_customers, x="customerName", y="lineTotal", title="Top 10 khach hang theo doanh thu")
    c5.plotly_chart(fig_customer, use_container_width=True)

    top_products = (
        df.groupby("productName", as_index=False)["lineTotal"]
        .sum()
        .sort_values("lineTotal", ascending=False)
        .head(10)
    )
    fig_product = px.bar(top_products, x="productName", y="lineTotal", title="Top 10 mat hang theo doanh thu")
    c6.plotly_chart(fig_product, use_container_width=True)


def render_pivot_and_chart(df: pd.DataFrame) -> None:
    st.subheader("Pivot va bieu do tuy bien")

    dimensions = ["orderDate", "country", "customerName", "productLine", "productName", "status"]
    metrics = {
        "Doanh thu": "lineTotal",
        "So luong": "quantityOrdered",
        "Gia ban": "priceEach",
    }

    c1, c2, c3, c4 = st.columns(4)
    idx = c1.selectbox("Hang (index)", ["(none)"] + dimensions)
    col = c2.selectbox("Cot (columns)", ["(none)"] + dimensions)
    metric_label = c3.selectbox("Chi so", list(metrics.keys()))
    agg = c4.selectbox("Tong hop", ["sum", "mean", "count", "max", "min"])

    index_col = None if idx == "(none)" else idx
    column_col = None if col == "(none)" else col
    value_col = metrics[metric_label]

    if index_col is None and column_col is None:
        st.warning("Vui lòng chọn ít nhất một giá trị cho hàng (index) hoặc cột (columns) để tạo pivot table.")
        return

    pivot_df = pd.pivot_table(
        df,
        index=index_col,
        columns=column_col,
        values=value_col,
        aggfunc=agg,
        fill_value=0,
    )

    st.dataframe(pivot_df, use_container_width=True)

    st.caption("Chọn các loại biểu đồ để hiển thị:")
    chart_types = st.multiselect("Loại biểu đồ", ["Bar", "Line", "Scatter", "Pie"], default=["Bar"])

    for chart_type in chart_types:
        if chart_type == "Bar":
            fig = px.bar(pivot_df.reset_index(), x=index_col, y=pivot_df.columns, title=f"Bar Chart: {metric_label} ({agg})")
            st.plotly_chart(fig, use_container_width=True)
        elif chart_type == "Line":
            fig = px.line(pivot_df.reset_index(), x=index_col, y=pivot_df.columns, title=f"Line Chart: {metric_label} ({agg})")
            st.plotly_chart(fig, use_container_width=True)
        elif chart_type == "Scatter":
            fig = px.scatter(pivot_df.reset_index(), x=index_col, y=pivot_df.columns, title=f"Scatter Plot: {metric_label} ({agg})")
            st.plotly_chart(fig, use_container_width=True)
        elif chart_type == "Pie":
            if column_col is None:
                st.warning("Pie Chart yêu cầu phải chọn một giá trị cho cột (columns). Vui lòng chọn cột để tiếp tục.")
                continue
            pie_data = pivot_df.sum(axis=0).reset_index()
            pie_data.columns = [column_col, value_col]
            fig = px.pie(pie_data, names=column_col, values=value_col, title=f"Pie Chart: {metric_label} ({agg})")
            st.plotly_chart(fig, use_container_width=True)


def render_reports(df: pd.DataFrame) -> None:
    st.subheader("Bao cao")

    report_type = st.selectbox(
        "Loai bao cao",
        [
            "Doanh thu theo thang",
            "Doanh thu theo quoc gia",
            "Doanh thu theo khach hang",
            "Doanh thu theo dong san pham",
            "Chi tiet giao dich",
        ],
    )

    if report_type == "Doanh thu theo thang":
        report_df = (
            df.assign(month=df["orderDate"].dt.to_period("M").dt.to_timestamp())
            .groupby("month", as_index=False)["lineTotal"]
            .sum()
            .rename(columns={"lineTotal": "revenue"})
            .sort_values("month")
        )
    elif report_type == "Doanh thu theo quoc gia":
        report_df = (
            df.groupby("country", as_index=False)["lineTotal"]
            .sum()
            .rename(columns={"lineTotal": "revenue"})
            .sort_values("revenue", ascending=False)
        )
    elif report_type == "Doanh thu theo khach hang":
        report_df = (
            df.groupby(["customerNumber", "customerName"], as_index=False)["lineTotal"]
            .sum()
            .rename(columns={"lineTotal": "revenue"})
            .sort_values("revenue", ascending=False)
        )
    elif report_type == "Doanh thu theo dong san pham":
        report_df = (
            df.groupby("productLine", as_index=False)["lineTotal"]
            .sum()
            .rename(columns={"lineTotal": "revenue"})
            .sort_values("revenue", ascending=False)
        )
    else:
        report_df = df.sort_values("orderDate", ascending=False)

    st.dataframe(report_df, use_container_width=True)

    col_csv, col_xlsx = st.columns(2)
    col_csv.download_button(
        "Tai bao cao CSV",
        data=to_csv_bytes(report_df),
        file_name="classicmodels_report.csv",
        mime="text/csv",
        use_container_width=True,
    )
    col_xlsx.download_button(
        "Tai bao cao Excel",
        data=to_excel_bytes(report_df),
        file_name="classicmodels_report.xlsx",
        mime="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        use_container_width=True,
    )


def main() -> None:
    try:
        _ = get_engine()
        min_date, max_date = get_date_bounds()
    except Exception as exc:
        st.error(f"Khong ket noi duoc CSDL: {exc}")
        st.info("Kiem tra bien moi truong DB_HOST/DB_PORT/DB_NAME/DB_USER/DB_PASSWORD")
        st.stop()

    st.sidebar.header("Khoang thoi gian")
    start_date = st.sidebar.date_input("Tu ngay", min_date, min_value=min_date, max_value=max_date)
    end_date = st.sidebar.date_input("Den ngay", max_date, min_value=min_date, max_value=max_date)

    if start_date > end_date:
        st.error("Ngay bat dau phai nho hon hoac bang ngay ket thuc")
        st.stop()

    data = load_sales_data(start_date, end_date)

    if data.empty:
        st.warning("Khong co du lieu trong khoang thoi gian da chon")
        st.stop()

    filtered_data = apply_filters(data)

    if filtered_data.empty:
        st.warning("Khong co du lieu sau khi ap bo loc")
        st.stop()

    tab1, tab2, tab3 = st.tabs(["Tong quan", "Pivot & Chart", "Bao cao & Search"])

    with tab1:
        render_overview(filtered_data)

    with tab2:
        render_pivot_and_chart(filtered_data)

    with tab3:
        render_reports(filtered_data)


if __name__ == "__main__":
    main()
