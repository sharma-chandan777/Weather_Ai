
function Navbar({ activePage, setActivePage }) {

  const navItems = [
    { id: "home", label: "Dashboard", icon: "" },
    { id: "assistant", label: "AI Assistant", icon: "✨ " },
  ];

  const handleNavClick = (id) => {
    setActivePage(id);
  };

  return (
      <nav className="navbar">
        <div className="nav-inner">

          {/* Logo */}
          <div
              className="logo"
              onClick={() => handleNavClick("home")}
              role="button"
              tabIndex={0}
          >
            <div className="logo-icon">☁</div>
            <span>WeatherSense</span>
          </div>

          {/* Navigation Links */}
          <div className="nav-links">
            {navItems.map((item) => {
              const isActive = activePage === item.id;

              return (
                  <button
                      key={item.id}
                      className={isActive ? "active" : ""}
                      onClick={() => handleNavClick(item.id)}
                      aria-current={isActive ? "page" : undefined}
                  >
                    {item.icon}
                    {item.label}
                  </button>
              );
            })}
          </div>

        </div>
      </nav>
  );
}

export default Navbar;
