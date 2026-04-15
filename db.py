import os
from datetime import date

import pandas as pd
import streamlit as st
from dotenv import load_dotenv
from sqlalchemy import create_engine, text


load_dotenv()


def _db_config() -> dict:
    return {
        "host": os.getenv("DB_HOST", "localhost"),
        "port": int(os.getenv("DB_PORT", "3306")),
        "name": os.getenv("DB_NAME", "classicmodels"),
        "user": os.getenv("DB_USER", "root"),
        "password": os.getenv("DB_PASSWORD", "123456"),
    }


@st.cache_resource
def get_engine():
    cfg = _db_config()
    url = (
        f"mysql+pymysql://{cfg['user']}:{cfg['password']}"
        f"@{cfg['host']}:{cfg['port']}/{cfg['name']}"
    )
    return create_engine(url, pool_pre_ping=True)


@st.cache_data(ttl=300)
def get_date_bounds() -> tuple[date, date]:
    engine = get_engine()
    query = text("SELECT MIN(orderDate) AS min_date, MAX(orderDate) AS max_date FROM orders")
    with engine.connect() as conn:
        row = conn.execute(query).mappings().first()

    min_date = row["min_date"]
    max_date = row["max_date"]

    if min_date is None or max_date is None:
        today = date.today()
        return today, today

    return min_date, max_date


@st.cache_data(ttl=300)
def load_sales_data(start_date: date, end_date: date) -> pd.DataFrame:
    engine = get_engine()
    query = text(
        """
        SELECT
            o.orderNumber,
            o.orderDate,
            o.requiredDate,
            o.shippedDate,
            o.status,
            c.customerNumber,
            c.customerName,
            c.country,
            p.productCode,
            p.productName,
            p.productLine,
            od.quantityOrdered,
            od.priceEach,
            (od.quantityOrdered * od.priceEach) AS lineTotal
        FROM orders o
        JOIN orderdetails od ON o.orderNumber = od.orderNumber
        JOIN customers c ON o.customerNumber = c.customerNumber
        JOIN products p ON od.productCode = p.productCode
        WHERE o.orderDate BETWEEN :start_date AND :end_date
        """
    )

    params = {
        "start_date": start_date,
        "end_date": end_date,
    }

    with engine.connect() as conn:
        df = pd.read_sql(query, conn, params=params)

    if df.empty:
        return df

    df["orderDate"] = pd.to_datetime(df["orderDate"])
    df["requiredDate"] = pd.to_datetime(df["requiredDate"])
    df["shippedDate"] = pd.to_datetime(df["shippedDate"])

    return df
