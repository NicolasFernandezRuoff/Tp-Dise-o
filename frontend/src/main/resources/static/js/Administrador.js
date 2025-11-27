
  document.getElementById("fileUpload").addEventListener("change", function(e){
    if(e.target.files.length > 0){
      alert("Archivo seleccionado: " + e.target.files[0].name);
    }
  });