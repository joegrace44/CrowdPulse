const MAX_BYTES = 4 * 1024 * 1024;  // keeps the request under 4mb for API Gateway and Lambda payload limits

// the image the user has chosen
let selectedFile = null;

// set up event listeners for the file input and the Clear button
$("file").addEventListener("change", (e) => chooseFile(e.target.files[0]));
$("clear").addEventListener("click", clearSelection);


// checks if the file is valid and shows a preview if it is.  If not, it sets an error message in the status area.
function chooseFile(file) {
  if (!file) return;
  if (!["image/jpeg", "image/png"].includes(file.type)) {
    return setStatus("Only JPEG or PNG images are supported");
  }
  if (file.size > MAX_BYTES) {
    return setStatus(`Image is ${(file.size / 1048576).toFixed(1)} MB – the limit is 4 MB`);
  }
  selectedFile = file;
  $("preview").src = URL.createObjectURL(file);   // show the image locally – nothing is uploaded
  $("preview").hidden = false;
  $("fileMeta").textContent = `${file.name} · ${(file.size / 1024).toFixed(0)} KB`;
  setStatus("Frame selected");
}

// resets values when user clicks clear
function clearSelection() {
  selectedFile = null;
  $("file").value = "";
  $("preview").hidden = true;
  $("fileMeta").textContent = "";
  setStatus("Waiting for a frame");
}


// helpers

// returns the element with the given id.
function $(id) {
  return document.getElementById(id);
}

// sets the status message in the UI
function setStatus(text) {
  $("status").textContent = text;
}
