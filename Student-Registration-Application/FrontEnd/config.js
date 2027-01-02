
"use strict";

const frontendLocation = window.location;
const isLocalFrontend = frontendLocation.hostname === "localhost"
  || frontendLocation.hostname === "127.0.0.1";

window.SCHOOL_API_BASE_URL = window.SCHOOL_API_BASE_URL
  || (frontendLocation.port === "3000"
    ? frontendLocation.origin
    : (isLocalFrontend
      ? "http://localhost:8080"
      : `${frontendLocation.protocol}//${frontendLocation.hostname}:8080`));
