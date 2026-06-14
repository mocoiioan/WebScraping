import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom';

export default function MainApp() {
  const [products, setProducts] = useState([]);
  const [pdfFile, setPdfFile] = useState(null);
  
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');
  const [sortOrder, setSortOrder] = useState('');

  const navigate = useNavigate();

  const API_PRODUCTS_URL = 'http://localhost:8080/api/products';
  const API_PDF_URL = 'http://localhost:8080/api/items/uploadPdf';

  useEffect(() => {
    fetchProducts();
  }, []);

  const fetchProducts = async () => {
    try {
      const response = await axios.get(`${API_PRODUCTS_URL}/getAll`);
      setProducts(response.data);
    } catch (error) {
      console.error(error);
    }
  };

  const deleteProduct = async (id) => {
    try {
      await axios.delete(`${API_PRODUCTS_URL}/delete/${id}`);
      fetchProducts();
    } catch (error) {
      console.error(error);
    }
  };

  const parsePrice = (priceStr) => {
    if (!priceStr) return 0;
    const cleanStr = String(priceStr).replace(/[^\d.-]/g, '');
    return parseFloat(cleanStr) || 0;
  };

  const editProduct = async (product) => {
    const newPrice = window.prompt("Update price:", product.productPrice);
    const newDesc = window.prompt("Update description:", product.productDescription);

    if ((newPrice !== null && newPrice !== product.productPrice) || 
        (newDesc !== null && newDesc !== product.productDescription)) {
      try {
        const finalPrice = newPrice !== null ? newPrice : product.productPrice;
        let finalPriceRon = product.productPriceRON;

        if (newPrice !== null && newPrice !== product.productPrice) {
          const rateResponse = await axios.get("https://api.frankfurter.dev/v1/latest?base=USD&symbols=RON");
          const rate = rateResponse.data.rates.RON;
          finalPriceRon = (parsePrice(finalPrice) * rate).toFixed(2) + " RON";
        }

        const updatedProduct = { 
          ...product, 
          productPrice: finalPrice,
          productDescription: newDesc !== null ? newDesc : product.productDescription,
          productPriceRON: finalPriceRon
        };

        await axios.put(`${API_PRODUCTS_URL}/update/${product.id}`, updatedProduct);
        fetchProducts();
      } catch (error) {
        console.error(error);
      }
    }
  };

  const handleFileChange = (event) => {
    setPdfFile(event.target.files[0]);
  };

  const uploadPdf = async () => {
    if (!pdfFile) {
      alert("Choose a PDF file first");
      return;
    }

    const formData = new FormData();
    formData.append("file", pdfFile);

    try {
      const response = await axios.post(API_PDF_URL, formData, {
        responseType: 'blob'
      });

      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', 'extracted_items.csv');
      document.body.appendChild(link);
      link.click();
      link.parentNode.removeChild(link);

    } catch (error) {
      console.error(error);
    }
  };

  const handleLogout = () => {
    localStorage.removeItem('isAuthenticated');
    navigate('/');
  };

  let displayedProducts = [...products];

  if (minPrice !== '') {
    displayedProducts = displayedProducts.filter(p => parsePrice(p.productPrice) >= parseFloat(minPrice));
  }
  
  if (maxPrice !== '') {
    displayedProducts = displayedProducts.filter(p => parsePrice(p.productPrice) <= parseFloat(maxPrice));
  }

  if (sortOrder === 'asc') {
    displayedProducts.sort((a, b) => parsePrice(a.productPrice) - parsePrice(b.productPrice));
  } else if (sortOrder === 'desc') {
    displayedProducts.sort((a, b) => parsePrice(b.productPrice) - parsePrice(a.productPrice));
  }

  return (
    <div className="container mt-5">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h1>Main Page</h1>
        <button className="btn btn-outline-danger" onClick={handleLogout}>Log Out</button>
      </div>

      <div className="card mb-5 p-4 bg-light">
        <h3>Process bill</h3>
        <div className="d-flex gap-3 align-items-center mt-3">
          <input type="file" className="form-control w-50" accept=".pdf" onChange={handleFileChange} />
          <button className="btn btn-success" onClick={uploadPdf}>Generate CSV</button>
        </div>
      </div>

      <h3>Products</h3>
      
      <div className="row mb-3 mt-3">
        <div className="col-md-3">
          <input 
            type="number" 
            className="form-control" 
            placeholder="Min Price (USD)" 
            value={minPrice}
            onChange={(e) => setMinPrice(e.target.value)} 
          />
        </div>
        <div className="col-md-3">
          <input 
            type="number" 
            className="form-control" 
            placeholder="Max Price (USD)" 
            value={maxPrice}
            onChange={(e) => setMaxPrice(e.target.value)} 
          />
        </div>
        <div className="col-md-3">
          <select 
            className="form-select" 
            value={sortOrder} 
            onChange={(e) => setSortOrder(e.target.value)}
          >
            <option value="">No Sort</option>
            <option value="asc">Price: Low to High</option>
            <option value="desc">Price: High to Low</option>
          </select>
        </div>
      </div>

      <table className="table table-bordered table-striped mt-3">
        <thead className="table-dark">
          <tr>
            <th>ID</th>
            <th>Picture</th>
            <th>Name</th>
            <th>Price</th>
            <th>RON</th>
            <th>Desc</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          {displayedProducts.map((p) => (
            <tr key={p.id}>
              <td>{p.id}</td>
              <td>
                <img src={p.pictureURL} alt={p.productName} style={{ width: '50px' }} />
              </td>
              <td>{p.productName}</td>
              <td>{p.productPrice}</td>
              <td>{p.productPriceRON || '-'}</td>
              <td>{p.productDescription ? p.productDescription.substring(0, 50) : ''}...</td>
              <td>
                <button className="btn btn-primary btn-sm me-2" onClick={() => editProduct(p)}>Edit</button>
                <button className="btn btn-danger btn-sm" onClick={() => deleteProduct(p.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}