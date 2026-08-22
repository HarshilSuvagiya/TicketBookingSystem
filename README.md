<a id="readme-top"></a>

<!-- PROJECT LOGO -->
<br />
<div align="center">
  <img src="https://img.icons8.com/nolan/256/money-yours.png" alt="Logo" width="80" height="80">

  <h3 align="center">Smart Splitter</h3>

  <p align="center">
    A robust, enterprise-grade Expense Management platform for individuals and communities.
    <br />
    <br />
    ·
    <a href="#-about-the-project">Report Bug</a>
    ·
    <a href="#-about-the-project">Request Feature</a>
  </p>
</div>

<!-- BADGES -->
<div align="center">
  <img src="https://img.shields.io/badge/Python-3776AB?style=for-the-badge&logo=python&logoColor=white" alt="Python" />
  <img src="https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB" alt="React" />
  <img src="https://img.shields.io/badge/Django-092E20?style=for-the-badge&logo=django&logoColor=white" alt="Django" />
  <img src="https://img.shields.io/badge/Tailwind_CSS-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white" alt="Tailwind CSS" />
</div>

<br />

<!-- TABLE OF CONTENTS -->
<details>
  <summary>Table of Contents</summary>
  <ol>
    <li>
      <a href="#-about-the-project">About The Project</a>
      <ul>
        <li><a href="#built-with">Built With</a></li>
        <li><a href="#screenshots">Screenshots</a></li>
      </ul>
    </li>
    <li>
      <a href="#-getting-started">Getting Started</a>
      <ul>
        <li><a href="#prerequisites">Prerequisites</a></li>
        <li><a href="#installation">Installation</a></li>
      </ul>
    </li>
    <li><a href="#-features">Features</a></li>
    <li><a href="#-contributing">Contributing</a></li>
    <li><a href="#-license">License</a></li>
    <li><a href="#-contact">Contact</a></li>
  </ol>
</details>

---

<!-- ABOUT THE PROJECT -->
## 🚀 About The Project

**Smart Splitter** is a full-stack expense management application engineered to solve the complex problem of shared financial ledgers. Whether it's a road trip with friends or shared apartment expenses, Smart Splitter automatically tracks and calculates precise settlements to ensure nobody gets shortchanged.

Designed with modern UI/UX principles (Glassmorphism, Dark Layouts) and built on top of a highly optimized decoupled REST architecture, it stands as a professional, scalable product ready for deployment.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

### Screenshots
Here is a highlight of the application interfaces:

1. **Secure Registration & Login Portal**
   <br />
   <img src="screenshots/1_registration.png" alt="Registration Screen" width="100%">
   <br /><br />

2. **Core Dashboard & Settlements Interface**
   <br />
   <img src="screenshots/2_dashboard.png" alt="Dashboard Screen" width="100%">
   <br /><br />

3. **User Profile & Configuration**
   <br />
   <img src="screenshots/3_profile.png" alt="Profile Screen" width="100%">

<p align="right">(<a href="#readme-top">back to top</a>)</p>

### Built With

The platform relies on enterprise-grade open source software:

* [![React][React.js]][React-url]
* [![Django][Django.rs]][Django-url]
* [![Vite][Vite.js]][Vite-url]
* [![Tailwind][Tailwind.css]][Tailwind-url]

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- GETTING STARTED -->
## 💻 Getting Started

This guide details how to get the project up and running on your local machine for development and testing.

### Prerequisites

Ensure you have the following installed on your system:
* Node.js (v18.x or later)
* Python (v3.10 or later) & `pip`
* Git

### Installation

Below is the step-by-step setup procedure.

1. **Clone the repo**
   ```sh
   git clone https://github.com/your_username/Smart-Splitter.git
   cd Smart-Splitter
   ```

2. **Setup the Backend (Django)**
   ```sh
   cd demo_SES/backend
   python -m venv venv
   ```
   *Activate the Virtual Environment:*
   * Windows: `.\venv\Scripts\activate`
   * Unix/MacOS: `source venv/bin/activate`
   ```sh
   pip install -r requirements.txt
   python manage.py migrate
   python manage.py runserver
   ```

3. **Setup the Frontend (React)**
   *Open a new terminal session.*
   ```sh
   cd demo_SES/frontend
   npm install
   npm run dev
   ```

The application will now be running concurrently at `http://localhost:5173/` connected to the backend API at `:8000`.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- FEATURES -->
## ✨ Features

- **JWT Authentication:** Stateful token-based authentication using HTTP-Only strategies.
- **Group Splitting Mathematics:** Intelligent ledger splitting minimizing transaction loops.
- **Dynamic Charting:** Interactive visualization of expenses.
- **Asset Processing:** High-performance RESTful APIs to handle and map group interactions.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- CONTRIBUTING -->
## 🤝 Contributing

Contributions are what make the open source community such an amazing place to learn, inspire, and create. Any contributions you make are **greatly appreciated**.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- LICENSE -->
## 📝 License

Distributed under the MIT License. See `LICENSE.txt` for more information.

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- CONTACT -->
## 📫 Contact

Project Link: [https://github.com/HarshilSuvagiya/Smart-Expense-Splitter](https://github.com/your_username/Smart-Splitter)

<p align="right">(<a href="#readme-top">back to top</a>)</p>

<!-- MARKDOWN LINKS & IMAGES -->
[React.js]: https://img.shields.io/badge/React-20232A?style=for-the-badge&logo=react&logoColor=61DAFB
[React-url]: https://reactjs.org/
[Tailwind.css]: https://img.shields.io/badge/Tailwind_CSS-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white
[Tailwind-url]: https://tailwindcss.com/
[Django.rs]: https://img.shields.io/badge/Django-092E20?style=for-the-badge&logo=django&logoColor=white
[Django-url]: https://www.djangoproject.com/
[Vite.js]: https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white
[Vite-url]: https://vitejs.dev/
