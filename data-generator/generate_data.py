#!/usr/bin/env python3
"""
Data Generator for REST Performance Benchmark
Generates 2000 categories and 100,000 items (avg 50 per category)
"""

import random
import string
import psycopg2
from psycopg2.extras import execute_batch
import sys

# Database configuration
DB_CONFIG = {
    'host': 'localhost',
    'port': 5432,
    'database': 'benchmark_db',
    'user': 'postgres',
    'password': 'postgres'
}

def generate_code(prefix, index):
    """Generate unique code"""
    return f"{prefix}{index:06d}"

def generate_name(entity_type, index):
    """Generate name"""
    return f"{entity_type} {index}"

def generate_description(size_kb=5):
    """Generate description text (simulate payload)"""
    chars = string.ascii_letters + string.digits + ' '
    # Approx 1KB = 1000 chars, 5KB = 5000 chars
    return ''.join(random.choices(chars, k=size_kb * 1000))

def generate_categories(conn, count=2000):
    """Generate categories"""
    cursor = conn.cursor()
    
    categories = []
    for i in range(1, count + 1):
        code = generate_code('CAT', i)
        name = generate_name('Category', i)
        categories.append((code, name))
    
    execute_batch(
        cursor,
        "INSERT INTO category (code, name) VALUES (%s, %s)",
        categories
    )
    
    conn.commit()
    cursor.close()
    print(f"Generated {count} categories")

def generate_items(conn, category_count=2000, items_per_category=50):
    """Generate items"""
    cursor = conn.cursor()
    
    # Get all category IDs
    cursor.execute("SELECT id FROM category ORDER BY id")
    category_ids = [row[0] for row in cursor.fetchall()]
    
    items = []
    item_id = 1
    
    for category_id in category_ids:
        # Vary items per category (40-60)
        count = random.randint(40, 60)
        
        for _ in range(count):
            sku = generate_code('SKU', item_id)
            name = generate_name('Item', item_id)
            price = round(random.uniform(10.0, 1000.0), 2)
            stock = random.randint(0, 1000)
            
            items.append((sku, name, price, stock, category_id))
            item_id += 1
            
            # Batch insert every 1000 items
            if len(items) >= 1000:
                execute_batch(
                    cursor,
                    "INSERT INTO item (sku, name, price, stock, category_id) VALUES (%s, %s, %s, %s, %s)",
                    items
                )
                conn.commit()
                items = []
                print(f"Generated {item_id} items...")
    
    # Insert remaining items
    if items:
        execute_batch(
            cursor,
            "INSERT INTO item (sku, name, price, stock, category_id) VALUES (%s, %s, %s, %s, %s)",
            items
        )
        conn.commit()
    
    cursor.close()
    print(f"Generated {item_id - 1} items total")

def main():
    """Main function"""
    try:
        conn = psycopg2.connect(**DB_CONFIG)
        print("Connected to database")
        
        # Clear existing data
        cursor = conn.cursor()
        cursor.execute("TRUNCATE TABLE item CASCADE")
        cursor.execute("TRUNCATE TABLE category CASCADE")
        conn.commit()
        cursor.close()
        print("Cleared existing data")
        
        # Generate data
        generate_categories(conn, 2000)
        generate_items(conn, 2000, 50)
        
        conn.close()
        print("Data generation complete!")
        
    except psycopg2.Error as e:
        print(f"Database error: {e}")
        sys.exit(1)
    except Exception as e:
        print(f"Error: {e}")
        sys.exit(1)

if __name__ == "__main__":
    main()

