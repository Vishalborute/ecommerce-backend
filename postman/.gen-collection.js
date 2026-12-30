// Temporary generator for the E-Commerce Backend test collection (deleted after use)
const fs = require('fs');
const path = require('path');

const ROOT = path.join(__dirname, 'collections', 'E-Commerce Backend Tests');

const q = (s) => "'" + String(s).replace(/'/g, "''") + "'";
const block = (code, ind) => code.split('\n').map((l) => (l ? ind + l : l)).join('\n');
const safe = (n) => n.replace(/[\\/:*?"<>|]/g, '-');
const raw = (s) => ({ raw: s });
const J = (o) => {
  const parts = Object.entries(o).map(([k, v]) => {
    let val;
    if (v === null) val = 'null';
    else if (typeof v === 'object') val = v.raw;
    else if (typeof v === 'number') val = String(v);
    else val = JSON.stringify(v);
    return '  ' + JSON.stringify(k) + ': ' + val;
  });
  return '{\n' + parts.join(',\n') + '\n}';
};

// ---- test snippets ----
const t = (name, body) => 'pm.test(' + JSON.stringify(name) + ', function () {\n' + block(body, '  ') + '\n});';
const status = (c) => t('Status code is ' + c, 'pm.response.to.have.status(' + c + ');');
const timing = t('Response time is under 5000 ms', 'pm.expect(pm.response.responseTime).to.be.below(5000);');
const isJson = t('Response is JSON', "pm.expect(pm.response.headers.get('Content-Type')).to.include('json');");
const json = (name, body) => t(name, 'const json = pm.response.json();\n' + body);
const errKeys = (keys) =>
  json('Validation errors returned for: ' + keys.join(', '),
    keys.map((k) => 'pm.expect(json).to.have.property(' + JSON.stringify(k) + ');').join('\n'));
const failure = (c) => [status(c), timing];
const textIs = (s) => t('Body is "' + s + '"', 'pm.expect(pm.response.text()).to.eql(' + JSON.stringify(s) + ');');
const emptyBody = t('Body is empty', 'pm.expect(pm.response.text()).to.eql("");');

// ---- generator script (first request) ----
const GEN = `// Generates unique test data for this run (re-runnable; avoids unique-constraint collisions)
const uid = Date.now().toString(36) + Math.random().toString(36).slice(2, 6);
const phone = () => String(Math.floor(1000000000 + Math.random() * 9000000000));
const cv = pm.collectionVariables;
cv.set('runId', uid);
cv.set('userName', 'QA User ' + uid);
cv.set('userEmail', 'qa.' + uid + '@example.com');
cv.set('userPhone', phone());
cv.set('userPassword', 'Passw0rd-' + uid);
cv.set('userBName', 'QA User B ' + uid);
cv.set('userBEmail', 'qa.b.' + uid + '@example.com');
cv.set('userBPhone', phone());
cv.set('userBPassword', 'Passw0rd-B-' + uid);
cv.set('unusedEmail', 'qa.unused.' + uid + '@example.com');
cv.set('unusedPhone', phone());
cv.set('patchedName', 'Patched User ' + uid);
cv.set('putName', 'Put User ' + uid);
cv.set('putEmail', 'qa.put.' + uid + '@example.com');
cv.set('putPhone', phone());
cv.set('newPassword', 'NewPassw0rd-' + uid);
cv.set('categoryName', 'QA Category ' + uid);
cv.set('categoryBName', 'QA Category B ' + uid);
cv.set('categoryRenamed', 'QA Category Renamed ' + uid);
cv.set('productName', 'QA Product ' + uid);
cv.set('productBName', 'QA Product B ' + uid);
cv.set('productGhostName', 'QA Ghost Product ' + uid);
cv.set('productPutName', 'QA Product Put ' + uid);
cv.set('productPatchName', 'QA Product Patched ' + uid);
cv.set('productSearchUpper', ('QA Product ' + uid).toUpperCase());
cv.set('noMatchKeyword', 'zz-no-match-' + uid);
cv.set('productPrice', '100.50');
cv.set('productBPrice', '250.00');
['userId','userBId','categoryId','categoryBId','productId','productBId','oldPassword'].forEach(function (k) { cv.unset(k); });`;

const folders = [];
const add = (folder, order, r) => {
  let f = folders.find((x) => x.name === folder);
  if (!f) { f = { name: folder, items: [] }; folders.push(f); }
  f.items.push({ order, ...r });
};

let un = 0; const user = (r) => add('1 - Users', ++un * 1000, r);
let cn = 0; const cat = (r) => add('2 - Categories', ++cn * 1000, r);
let pn = 0; const prod = (r) => add('3 - Products', ++pn * 1000, r);
let dn = 0; const clean = (r) => add('4 - Cleanup and Dependency Checks', ++dn * 1000, r);

const BASE = '{{base_url}}';
const MISSING = '{{missingId}}';
const setVar = (k, expr) => "pm.collectionVariables.set('" + k + "', " + expr + ');';

// ======================= USERS =======================
user({ name: 'Create user - success (201)', method: 'POST', url: BASE + '/api/users', pre: GEN,
  body: J({ name: '{{userName}}', email: '{{userEmail}}', password: '{{userPassword}}', phoneNumber: '{{userPhone}}' }),
  tests: [status(201), timing, isJson,
    json('User created with expected fields and no password leak',
      'pm.expect(json.userId).to.be.a("number");\npm.expect(json.name).to.eql(pm.collectionVariables.get("userName"));\npm.expect(json.email).to.eql(pm.collectionVariables.get("userEmail"));\npm.expect(json.phoneNumber).to.eql(pm.collectionVariables.get("userPhone"));\npm.expect(json.role).to.eql("Customer");\npm.expect(json.createdAt).to.exist;\npm.expect(json).to.not.have.property("password");\n' + setVar('userId', 'json.userId'))] });
user({ name: 'Create second user - success (201)', method: 'POST', url: BASE + '/api/users',
  body: J({ name: '{{userBName}}', email: '{{userBEmail}}', password: '{{userBPassword}}', phoneNumber: '{{userBPhone}}' }),
  tests: [status(201), timing, json('Second user created', 'pm.expect(json.userId).to.be.a("number");\n' + setVar('userBId', 'json.userId'))] });
user({ name: 'Create user - duplicate email (409)', method: 'POST', url: BASE + '/api/users',
  body: J({ name: 'Dup Email', email: '{{userEmail}}', password: 'Passw0rd-dup', phoneNumber: '{{unusedPhone}}' }), tests: failure(409) });
user({ name: 'Create user - duplicate phone (409)', method: 'POST', url: BASE + '/api/users',
  body: J({ name: 'Dup Phone', email: '{{unusedEmail}}', password: 'Passw0rd-dup', phoneNumber: '{{userPhone}}' }), tests: failure(409) });
user({ name: 'Create user - invalid fields (400)', method: 'POST', url: BASE + '/api/users',
  body: J({ name: '', email: 'not-an-email', password: 'short', phoneNumber: '123' }),
  tests: [...failure(400), errKeys(['name', 'email', 'password', 'phoneNumber'])] });
user({ name: 'Create user - empty body fields (400)', method: 'POST', url: BASE + '/api/users', body: '{}',
  tests: [...failure(400), errKeys(['name', 'email', 'password'])] });
user({ name: 'Get user by id - success (200)', method: 'GET', url: BASE + '/api/users/{{userId}}',
  tests: [status(200), timing, isJson, json('Returns the created user', 'pm.expect(json.userId).to.eql(Number(pm.collectionVariables.get("userId")));\npm.expect(json.email).to.eql(pm.collectionVariables.get("userEmail"));\npm.expect(json.role).to.eql("Customer");')] });
user({ name: 'Get user by id - not found (404)', method: 'GET', url: BASE + '/api/users/' + MISSING, tests: failure(404) });
user({ name: 'Get user by id - non-numeric id (400)', method: 'GET', url: BASE + '/api/users/abc', tests: failure(400) });
user({ name: 'Get user by email - success (200)', method: 'GET', url: BASE + '/api/users/email?email={{userEmail}}', query: [['email', '{{userEmail}}']],
  tests: [status(200), timing, json('Returns the matching user', 'pm.expect(json.email).to.eql(pm.collectionVariables.get("userEmail"));\npm.expect(json.userId).to.eql(Number(pm.collectionVariables.get("userId")));')] });
user({ name: 'Get user by email - not found (404)', method: 'GET', url: BASE + '/api/users/email?email={{unusedEmail}}', query: [['email', '{{unusedEmail}}']], tests: failure(404) });
user({ name: 'Get user by email - missing parameter (400)', method: 'GET', url: BASE + '/api/users/email', tests: failure(400) });
user({ name: 'Get user by email - malformed email (400 or 404)', method: 'GET', url: BASE + '/api/users/email?email=not-an-email', query: [['email', 'not-an-email']],
  tests: [t('Status is 400 (param validation) or 404 (no such user)', 'pm.expect([400, 404]).to.include(pm.response.code);'), timing] });
user({ name: 'Get all users - success (200)', method: 'GET', url: BASE + '/api/users',
  tests: [status(200), timing, json('Array containing both created users', 'pm.expect(json).to.be.an("array");\nconst ids = json.map(function (u) { return u.userId; });\npm.expect(ids).to.include(Number(pm.collectionVariables.get("userId")));\npm.expect(ids).to.include(Number(pm.collectionVariables.get("userBId")));')] });
user({ name: 'Patch user name - success (200)', method: 'PATCH', url: BASE + '/api/users/{{userId}}', body: J({ name: '{{patchedName}}' }),
  tests: [status(200), timing, json('Name updated, email unchanged', 'pm.expect(json.name).to.eql(pm.collectionVariables.get("patchedName"));\npm.expect(json.email).to.eql(pm.collectionVariables.get("userEmail"));')] });
user({ name: 'Patch user phone - success (200)', method: 'PATCH', url: BASE + '/api/users/{{userId}}', body: J({ phoneNumber: '{{unusedPhone}}' }),
  tests: [status(200), timing, json('Phone updated', 'pm.expect(json.phoneNumber).to.eql(pm.collectionVariables.get("unusedPhone"));\n' + setVar('userPhone', 'json.phoneNumber'))] });
user({ name: 'Patch user - email already used (409)', method: 'PATCH', url: BASE + '/api/users/{{userId}}', body: J({ email: '{{userBEmail}}' }), tests: failure(409) });
user({ name: 'Patch user - phone already used (409)', method: 'PATCH', url: BASE + '/api/users/{{userId}}', body: J({ phoneNumber: '{{userBPhone}}' }), tests: failure(409) });
user({ name: 'Patch user - blank name (400)', method: 'PATCH', url: BASE + '/api/users/{{userId}}', body: J({ name: '   ' }), tests: failure(400) });
user({ name: 'Patch user - not found (404)', method: 'PATCH', url: BASE + '/api/users/' + MISSING, body: J({ name: 'Ghost' }), tests: failure(404) });
user({ name: 'Update user (PUT) - success (200)', method: 'PUT', url: BASE + '/api/users/{{userId}}', body: J({ name: '{{putName}}', email: '{{putEmail}}', phoneNumber: '{{putPhone}}' }),
  tests: [status(200), timing, json('All fields replaced', 'pm.expect(json.name).to.eql(pm.collectionVariables.get("putName"));\npm.expect(json.email).to.eql(pm.collectionVariables.get("putEmail"));\npm.expect(json.phoneNumber).to.eql(pm.collectionVariables.get("putPhone"));\n' + setVar('userEmail', 'json.email') + '\n' + setVar('userPhone', 'json.phoneNumber'))] });
user({ name: 'Update user (PUT) - invalid fields (400)', method: 'PUT', url: BASE + '/api/users/{{userId}}', body: J({ name: '', email: 'bad-email', phoneNumber: '12' }),
  tests: [...failure(400), errKeys(['name', 'email', 'phoneNumber'])] });
user({ name: 'Update user (PUT) - not found (404)', method: 'PUT', url: BASE + '/api/users/' + MISSING, body: J({ name: 'Ghost', email: '{{unusedEmail}}', phoneNumber: '{{unusedPhone}}' }), tests: failure(404) });
user({ name: 'Get user by email - after update (200)', method: 'GET', url: BASE + '/api/users/email?email={{userEmail}}', query: [['email', '{{userEmail}}']],
  tests: [status(200), json('Email lookup reflects the PUT', 'pm.expect(json.userId).to.eql(Number(pm.collectionVariables.get("userId")));')] });
user({ name: 'Change password - wrong current password (400)', method: 'PATCH', url: BASE + '/api/users/{{userId}}/password', body: J({ currentPassword: 'WrongPassword-123', newPassword: '{{newPassword}}' }), tests: failure(400) });
user({ name: 'Change password - new password too short (400)', method: 'PATCH', url: BASE + '/api/users/{{userId}}/password', body: J({ currentPassword: '{{userPassword}}', newPassword: 'short' }),
  tests: [...failure(400), errKeys(['newPassword'])] });
user({ name: 'Change password - blank current password (400)', method: 'PATCH', url: BASE + '/api/users/{{userId}}/password', body: J({ currentPassword: '', newPassword: '{{newPassword}}' }),
  tests: [...failure(400), errKeys(['currentPassword'])] });
user({ name: 'Change password - same as current (409)', method: 'PATCH', url: BASE + '/api/users/{{userId}}/password', body: J({ currentPassword: '{{userPassword}}', newPassword: '{{userPassword}}' }), tests: failure(409) });
user({ name: 'Change password - success (204)', method: 'PATCH', url: BASE + '/api/users/{{userId}}/password', body: J({ currentPassword: '{{userPassword}}', newPassword: '{{newPassword}}' }),
  tests: [status(204), timing, emptyBody, t('Remember old/new password', setVar('oldPassword', 'pm.collectionVariables.get("userPassword")') + '\n' + setVar('userPassword', 'pm.collectionVariables.get("newPassword")'))] });
user({ name: 'Change password - old password no longer valid (400)', method: 'PATCH', url: BASE + '/api/users/{{userId}}/password', body: J({ currentPassword: '{{oldPassword}}', newPassword: 'AnotherPassw0rd-1' }), tests: failure(400) });
user({ name: 'Change password - user not found (404)', method: 'PATCH', url: BASE + '/api/users/' + MISSING + '/password', body: J({ currentPassword: 'Whatever-123', newPassword: 'Whatever-4567' }), tests: failure(404) });
user({ name: 'Delete second user - success (204)', method: 'DELETE', url: BASE + '/api/users/{{userBId}}', tests: [status(204), timing, emptyBody] });
user({ name: 'Delete user - success (204)', method: 'DELETE', url: BASE + '/api/users/{{userId}}', tests: [status(204), timing, emptyBody] });
user({ name: 'Get user by id - soft-deleted user (404)', method: 'GET', url: BASE + '/api/users/{{userId}}', tests: failure(404) });
user({ name: 'Get user by email - soft-deleted user (404)', method: 'GET', url: BASE + '/api/users/email?email={{userEmail}}', query: [['email', '{{userEmail}}']], tests: failure(404) });
user({ name: 'Delete user - already deleted (404)', method: 'DELETE', url: BASE + '/api/users/{{userId}}', tests: failure(404) });
user({ name: 'Delete user - not found (404)', method: 'DELETE', url: BASE + '/api/users/' + MISSING, tests: failure(404) });

// ======================= CATEGORIES =======================
cat({ name: 'Create category - success (200)', method: 'POST', url: BASE + '/api/category', body: J({ name: '{{categoryName}}' }),
  tests: [status(200), timing, isJson, json('Category created with zero products', 'pm.expect(json.id).to.be.a("number");\npm.expect(json.name).to.eql(pm.collectionVariables.get("categoryName"));\npm.expect(json.productCount).to.eql(0);\n' + setVar('categoryId', 'json.id'))] });
cat({ name: 'Create second category - success (200)', method: 'POST', url: BASE + '/api/category', body: J({ name: '{{categoryBName}}' }),
  tests: [status(200), timing, json('Second category created', 'pm.expect(json.id).to.be.a("number");\n' + setVar('categoryBId', 'json.id'))] });
cat({ name: 'Create category - duplicate name (409)', method: 'POST', url: BASE + '/api/category', body: J({ name: '{{categoryName}}' }), tests: failure(409) });
cat({ name: 'Create category - blank name (400)', method: 'POST', url: BASE + '/api/category', body: J({ name: '' }), tests: [...failure(400), errKeys(['name'])] });
cat({ name: 'Create category - missing name (400)', method: 'POST', url: BASE + '/api/category', body: '{}', tests: [...failure(400), errKeys(['name'])] });
cat({ name: 'Get category by id - success (200)', method: 'GET', url: BASE + '/api/category/{{categoryId}}',
  tests: [status(200), timing, json('Returns the category', 'pm.expect(json.id).to.eql(Number(pm.collectionVariables.get("categoryId")));\npm.expect(json.name).to.eql(pm.collectionVariables.get("categoryName"));\npm.expect(json.productCount).to.be.a("number");')] });
cat({ name: 'Get category by id - not found (404)', method: 'GET', url: BASE + '/api/category/' + MISSING, tests: failure(404) });
cat({ name: 'Get category by id - non-numeric id (400)', method: 'GET', url: BASE + '/api/category/abc', tests: failure(400) });
cat({ name: 'Get all categories - success (200)', method: 'GET', url: BASE + '/api/category',
  tests: [status(200), timing, json('Array containing both created categories', 'pm.expect(json).to.be.an("array");\nconst ids = json.map(function (c) { return c.id; });\npm.expect(ids).to.include(Number(pm.collectionVariables.get("categoryId")));\npm.expect(ids).to.include(Number(pm.collectionVariables.get("categoryBId")));\njson.forEach(function (c) { pm.expect(c).to.have.all.keys("id", "name", "productCount"); });')] });
cat({ name: 'Update category - success (200)', method: 'PUT', url: BASE + '/api/category/{{categoryId}}', body: J({ name: '{{categoryRenamed}}' }),
  tests: [status(200), timing, json('Category renamed', 'pm.expect(json.name).to.eql(pm.collectionVariables.get("categoryRenamed"));\n' + setVar('categoryName', 'json.name'))] });
cat({ name: 'Update category - duplicate name (409)', method: 'PUT', url: BASE + '/api/category/{{categoryId}}', body: J({ name: '{{categoryBName}}' }), tests: failure(409) });
cat({ name: 'Update category - blank name (400)', method: 'PUT', url: BASE + '/api/category/{{categoryId}}', body: J({ name: '  ' }), tests: [...failure(400), errKeys(['name'])] });
cat({ name: 'Update category - not found (404)', method: 'PUT', url: BASE + '/api/category/' + MISSING, body: J({ name: 'Ghost Category {{runId}}' }), tests: failure(404) });

// ======================= PRODUCTS =======================
const prodBody = (name, price, cid) => J({ name, price: raw(price), categoryId: raw(cid) });
prod({ name: 'Create product - success (200)', method: 'POST', url: BASE + '/api/products', body: prodBody('{{productName}}', '{{productPrice}}', '{{categoryId}}'),
  tests: [status(200), timing, isJson, json('Product created and linked to category', 'pm.expect(json.id).to.be.a("number");\npm.expect(json.name).to.eql(pm.collectionVariables.get("productName"));\npm.expect(Number(json.price)).to.eql(Number(pm.collectionVariables.get("productPrice")));\npm.expect(json.categoryId).to.eql(Number(pm.collectionVariables.get("categoryId")));\npm.expect(json.categoryName).to.eql(pm.collectionVariables.get("categoryName"));\n' + setVar('productId', 'json.id'))] });
prod({ name: 'Create second product - success (200)', method: 'POST', url: BASE + '/api/products', body: prodBody('{{productBName}}', '{{productBPrice}}', '{{categoryId}}'),
  tests: [status(200), timing, json('Second product created', 'pm.expect(json.id).to.be.a("number");\n' + setVar('productBId', 'json.id'))] });
prod({ name: 'Create product - duplicate name (409)', method: 'POST', url: BASE + '/api/products', body: prodBody('{{productName}}', '10.00', '{{categoryId}}'), tests: failure(409) });
prod({ name: 'Create product - category not found (404)', method: 'POST', url: BASE + '/api/products', body: prodBody('{{productGhostName}}', '10.00', MISSING), tests: failure(404) });
prod({ name: 'Create product - invalid fields (400)', method: 'POST', url: BASE + '/api/products', body: J({ name: '', price: -5, categoryId: null }),
  tests: [...failure(400), errKeys(['name', 'price', 'categoryId'])] });
prod({ name: 'Create product - zero price (400)', method: 'POST', url: BASE + '/api/products', body: prodBody('{{productGhostName}}', '0', '{{categoryId}}'), tests: [...failure(400), errKeys(['price'])] });
prod({ name: 'Get product by id - success (200)', method: 'GET', url: BASE + '/api/products/{{productId}}',
  tests: [status(200), timing, json('Returns the product', 'pm.expect(json.id).to.eql(Number(pm.collectionVariables.get("productId")));\npm.expect(json.name).to.eql(pm.collectionVariables.get("productName"));\npm.expect(json.categoryId).to.eql(Number(pm.collectionVariables.get("categoryId")));')] });
prod({ name: 'Get product by id - not found (404)', method: 'GET', url: BASE + '/api/products/' + MISSING, tests: failure(404) });
prod({ name: 'Get product by id - non-numeric id (400)', method: 'GET', url: BASE + '/api/products/abc', tests: failure(400) });
prod({ name: 'Get all products - defaults (200)', method: 'GET', url: BASE + '/api/products/getAll',
  tests: [status(200), timing, json('Page object with defaults page=0 size=10', 'pm.expect(json.content).to.be.an("array");\npm.expect(json.content.length).to.be.at.most(10);\npm.expect(json.totalElements).to.be.at.least(2);\npm.expect(json.number).to.eql(0);\npm.expect(json.size).to.eql(10);')] });
prod({ name: 'Get all products - paged, sorted by price desc (200)', method: 'GET', url: BASE + '/api/products/getAll?page=0&size=5&sortBy=price&direction=desc',
  query: [['page', '0'], ['size', '5'], ['sortBy', 'price'], ['direction', 'desc']],
  tests: [status(200), timing, json('At most 5 items sorted by price descending', 'pm.expect(json.content.length).to.be.at.most(5);\nconst prices = json.content.map(function (p) { return Number(p.price); });\nconst sorted = prices.slice().sort(function (a, b) { return b - a; });\npm.expect(prices).to.eql(sorted);')] });
prod({ name: 'Get all products - invalid sortBy (400)', method: 'GET', url: BASE + '/api/products/getAll?sortBy=categoryId', query: [['sortBy', 'categoryId']], tests: failure(400) });
prod({ name: 'Get all products - invalid direction (400)', method: 'GET', url: BASE + '/api/products/getAll?direction=sideways', query: [['direction', 'sideways']], tests: failure(400) });
prod({ name: 'Search products - by keyword (200)', method: 'GET', url: BASE + '/api/products/search?keyword={{productName}}', query: [['keyword', '{{productName}}']],
  tests: [status(200), timing, json('Contains the created product', 'pm.expect(json).to.be.an("array");\npm.expect(json.map(function (p) { return p.id; })).to.include(Number(pm.collectionVariables.get("productId")));')] });
prod({ name: 'Search products - case-insensitive (200)', method: 'GET', url: BASE + '/api/products/search?keyword={{productSearchUpper}}', query: [['keyword', '{{productSearchUpper}}']],
  tests: [status(200), json('Upper-case keyword still matches', 'pm.expect(json.map(function (p) { return p.id; })).to.include(Number(pm.collectionVariables.get("productId")));')] });
prod({ name: 'Search products - no match (200, empty)', method: 'GET', url: BASE + '/api/products/search?keyword={{noMatchKeyword}}', query: [['keyword', '{{noMatchKeyword}}']],
  tests: [status(200), json('Empty array', 'pm.expect(json).to.be.an("array").that.is.empty;')] });
prod({ name: 'Search products - missing keyword (400)', method: 'GET', url: BASE + '/api/products/search', tests: failure(400) });
prod({ name: 'Search products - blank keyword (400)', method: 'GET', url: BASE + '/api/products/search?keyword=%20', query: [['keyword', '%20']], tests: failure(400) });
prod({ name: 'Get products by category - success (200)', method: 'GET', url: BASE + '/api/products/category/{{categoryId}}',
  tests: [status(200), timing, json('Returns only products of the category, including ours', 'pm.expect(json).to.be.an("array");\nconst cid = Number(pm.collectionVariables.get("categoryId"));\njson.forEach(function (p) { pm.expect(p.categoryId).to.eql(cid); });\nconst ids = json.map(function (p) { return p.id; });\npm.expect(ids).to.include(Number(pm.collectionVariables.get("productId")));\npm.expect(ids).to.include(Number(pm.collectionVariables.get("productBId")));')] });
prod({ name: 'Get products by category - category not found (404)', method: 'GET', url: BASE + '/api/products/category/' + MISSING, tests: failure(404) });
prod({ name: 'Get products by price range - success (200)', method: 'GET', url: BASE + '/api/products/price?minPrice=50&maxPrice=150', query: [['minPrice', '50'], ['maxPrice', '150']],
  tests: [status(200), timing, json('Only products in range; includes first, excludes second', 'pm.expect(json).to.be.an("array");\njson.forEach(function (p) { pm.expect(Number(p.price)).to.be.within(50, 150); });\nconst ids = json.map(function (p) { return p.id; });\npm.expect(ids).to.include(Number(pm.collectionVariables.get("productId")));\npm.expect(ids).to.not.include(Number(pm.collectionVariables.get("productBId")));')] });
prod({ name: 'Get products by price range - min greater than max (400)', method: 'GET', url: BASE + '/api/products/price?minPrice=200&maxPrice=100', query: [['minPrice', '200'], ['maxPrice', '100']], tests: failure(400) });
prod({ name: 'Get products by price range - negative price (400)', method: 'GET', url: BASE + '/api/products/price?minPrice=-1&maxPrice=100', query: [['minPrice', '-1'], ['maxPrice', '100']], tests: failure(400) });
prod({ name: 'Get products by price range - missing maxPrice (400)', method: 'GET', url: BASE + '/api/products/price?minPrice=10', query: [['minPrice', '10']], tests: failure(400) });
prod({ name: 'Get products by price range - non-numeric (400)', method: 'GET', url: BASE + '/api/products/price?minPrice=abc&maxPrice=100', query: [['minPrice', 'abc'], ['maxPrice', '100']], tests: failure(400) });
prod({ name: 'Get products price greater-than - success (200)', method: 'GET', url: BASE + '/api/products/price/greater-than?price=200', query: [['price', '200']],
  tests: [status(200), timing, json('All prices above 200; includes second, excludes first', 'json.forEach(function (p) { pm.expect(Number(p.price)).to.be.above(200); });\nconst ids = json.map(function (p) { return p.id; });\npm.expect(ids).to.include(Number(pm.collectionVariables.get("productBId")));\npm.expect(ids).to.not.include(Number(pm.collectionVariables.get("productId")));')] });
prod({ name: 'Get products price greater-than - negative price (400)', method: 'GET', url: BASE + '/api/products/price/greater-than?price=-1', query: [['price', '-1']], tests: failure(400) });
prod({ name: 'Get products price greater-than - missing price (400)', method: 'GET', url: BASE + '/api/products/price/greater-than', tests: failure(400) });
prod({ name: 'Get products price less-than - success (200)', method: 'GET', url: BASE + '/api/products/price/less-than?price=200', query: [['price', '200']],
  tests: [status(200), timing, json('All prices below 200; includes first, excludes second', 'json.forEach(function (p) { pm.expect(Number(p.price)).to.be.below(200); });\nconst ids = json.map(function (p) { return p.id; });\npm.expect(ids).to.include(Number(pm.collectionVariables.get("productId")));\npm.expect(ids).to.not.include(Number(pm.collectionVariables.get("productBId")));')] });
prod({ name: 'Get products price less-than - negative price (400)', method: 'GET', url: BASE + '/api/products/price/less-than?price=-1', query: [['price', '-1']], tests: failure(400) });
prod({ name: 'Update product (PUT) - success (200)', method: 'PUT', url: BASE + '/api/products/{{productId}}', body: prodBody('{{productPutName}}', '120.75', '{{categoryBId}}'),
  tests: [status(200), timing, json('All fields replaced; moved to second category', 'pm.expect(json.name).to.eql(pm.collectionVariables.get("productPutName"));\npm.expect(Number(json.price)).to.eql(120.75);\npm.expect(json.categoryId).to.eql(Number(pm.collectionVariables.get("categoryBId")));\n' + setVar('productName', 'json.name'))] });
prod({ name: 'Update product (PUT) - duplicate name (409)', method: 'PUT', url: BASE + '/api/products/{{productId}}', body: prodBody('{{productBName}}', '120.75', '{{categoryId}}'), tests: failure(409) });
prod({ name: 'Update product (PUT) - category not found (404)', method: 'PUT', url: BASE + '/api/products/{{productId}}', body: prodBody('{{productGhostName}}', '120.75', MISSING), tests: failure(404) });
prod({ name: 'Update product (PUT) - product not found (404)', method: 'PUT', url: BASE + '/api/products/' + MISSING, body: prodBody('{{productGhostName}}', '120.75', '{{categoryId}}'), tests: failure(404) });
prod({ name: 'Update product (PUT) - invalid fields (400)', method: 'PUT', url: BASE + '/api/products/{{productId}}', body: J({ name: '', price: -1, categoryId: null }),
  tests: [...failure(400), errKeys(['name', 'price', 'categoryId'])] });
prod({ name: 'Patch product price - success (200)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: J({ price: raw('135.25') }),
  tests: [status(200), timing, json('Only price changed', 'pm.expect(Number(json.price)).to.eql(135.25);\npm.expect(json.name).to.eql(pm.collectionVariables.get("productName"));')] });
prod({ name: 'Patch product name - success (200)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: J({ name: '{{productPatchName}}' }),
  tests: [status(200), timing, json('Name changed', 'pm.expect(json.name).to.eql(pm.collectionVariables.get("productPatchName"));\n' + setVar('productName', 'json.name'))] });
prod({ name: 'Patch product category - success (200)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: J({ categoryId: raw('{{categoryId}}') }),
  tests: [status(200), timing, json('Moved back to first category', 'pm.expect(json.categoryId).to.eql(Number(pm.collectionVariables.get("categoryId")));\npm.expect(json.categoryName).to.eql(pm.collectionVariables.get("categoryName"));')] });
prod({ name: 'Patch product - empty body changes nothing (200)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: '{}',
  tests: [status(200), json('Product unchanged', 'pm.expect(json.name).to.eql(pm.collectionVariables.get("productName"));')] });
prod({ name: 'Patch product - blank name (400)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: J({ name: '   ' }), tests: failure(400) });
prod({ name: 'Patch product - duplicate name (409)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: J({ name: '{{productBName}}' }), tests: failure(409) });
prod({ name: 'Patch product - category not found (404)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: J({ categoryId: raw(MISSING) }), tests: failure(404) });
prod({ name: 'Patch product - negative price (400)', method: 'PATCH', url: BASE + '/api/products/{{productId}}', body: J({ price: -3 }), tests: [...failure(400), errKeys(['price'])] });
prod({ name: 'Patch product - product not found (404)', method: 'PATCH', url: BASE + '/api/products/' + MISSING, body: J({ price: raw('10.00') }), tests: failure(404) });

// ======================= CLEANUP =======================
clean({ name: 'Delete category that has products (409)', method: 'DELETE', url: BASE + '/api/category/{{categoryId}}', tests: failure(409) });
clean({ name: 'Delete product - success (200)', method: 'DELETE', url: BASE + '/api/products/{{productId}}', tests: [status(200), timing, textIs('Product removed')] });
clean({ name: 'Get product by id - deleted product (404)', method: 'GET', url: BASE + '/api/products/{{productId}}', tests: failure(404) });
clean({ name: 'Delete product - already deleted (404)', method: 'DELETE', url: BASE + '/api/products/{{productId}}', tests: failure(404) });
clean({ name: 'Delete second product - success (200)', method: 'DELETE', url: BASE + '/api/products/{{productBId}}', tests: [status(200), textIs('Product removed')] });
clean({ name: 'Delete category - success (200)', method: 'DELETE', url: BASE + '/api/category/{{categoryId}}', tests: [status(200), timing, textIs('Category deleted')] });
clean({ name: 'Delete second category - success (200)', method: 'DELETE', url: BASE + '/api/category/{{categoryBId}}', tests: [status(200), textIs('Category deleted')] });
clean({ name: 'Get category by id - deleted category (404)', method: 'GET', url: BASE + '/api/category/{{categoryId}}', tests: failure(404) });
clean({ name: 'Delete category - not found (404)', method: 'DELETE', url: BASE + '/api/category/' + MISSING, tests: failure(404) });
clean({ name: 'Delete product - not found (404)', method: 'DELETE', url: BASE + '/api/products/' + MISSING, tests: failure(404) });

// ======================= WRITE FILES =======================
const w = (p, c) => { fs.mkdirSync(path.dirname(p), { recursive: true }); fs.writeFileSync(p, c); };

w(path.join(ROOT, '.resources', 'definition.yaml'),
`$kind: collection
name: E-Commerce Backend Tests
description: |-
  Automated positive and negative tests for the User, Category and Product APIs (24 endpoints).
  Generated from the Spring Boot source. Run the folders in order (1 - Users, 2 - Categories, 3 - Products, 4 - Cleanup).
  The first request generates unique data and stores IDs in collection variables automatically.
variables:
  - key: base_url
    value: 'http://localhost:8080'
  - key: missingId
    value: '999999999'
`);

folders.forEach((f, i) => {
  const dir = path.join(ROOT, f.name);
  w(path.join(dir, '.resources', 'definition.yaml'), `$kind: collection\nname: ${q(f.name)}\norder: ${(i + 1) * 1000}\n`);
  f.items.forEach((r) => {
    let y = `$kind: http-request\nname: ${q(r.name)}\nmethod: ${r.method}\nurl: ${q(r.url)}\norder: ${r.order}\n`;
    if (r.query) {
      y += 'queryParams:\n' + r.query.map(([k, v]) => `  - key: ${q(k)}\n    value: ${q(v)}\n`).join('');
    }
    if (r.body) {
      y += 'headers:\n  - key: Content-Type\n    value: application/json\n';
      y += 'body:\n  type: json\n  content: |-\n' + block(r.body, '    ') + '\n';
    }
    y += 'scripts:\n';
    if (r.pre) y += `  - type: beforeRequest\n    language: text/javascript\n    code: |-\n${block(r.pre, '      ')}\n`;
    y += `  - type: afterResponse\n    language: text/javascript\n    code: |-\n${block(r.tests.join('\n\n'), '      ')}\n`;
    w(path.join(dir, safe(r.name) + '.request.yaml'), y);
  });
});
console.log('Generated', folders.reduce((n, f) => n + f.items.length, 0), 'requests');
