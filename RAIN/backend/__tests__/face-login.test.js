jest.mock('axios');
jest.mock('../models/User', () => ({findOne: jest.fn(), findById: jest.fn(), findByIdAndUpdate: jest.fn()}));
const axios = require('axios');
const User = require('../models/User');
const jwt = require('jsonwebtoken');
const controller = require('../controllers/faceController');
const authController = require('../controllers/authController');
const account = { _id: '507f1f77bcf86cd799439011', username: 'test', email: 'test@example.invalid', isAdmin: false, faceRegistered: true };
let req, res;
beforeEach(() => {
    jest.resetAllMocks();
    process.env.JWT_SECRET = 'test-only-secret';
    req = {path:'/login',body:{username:'test'}, file:{buffer:Buffer.from('test'),originalname:'face.jpg',mimetype:'image/jpeg'}};
    res = {status:jest.fn().mockReturnThis(), json:jest.fn().mockReturnThis()};
    User.findOne.mockResolvedValue(account);
    User.findById.mockResolvedValue(account);
    axios.post.mockResolvedValue({data:{success:true,verified:true}});
});
test('successful face login issues a session for the matched account',async()=>{
    await controller.verifyFace(req,res);
    const body=res.json.mock.calls[0][0];
    expect(body.verified).toBe(true);
    expect(jwt.verify(body.token.replace('Bearer ',''),process.env.JWT_SECRET).id).toBe(account._id);
    expect(body.user.faceRegistered).toBe(true);
    expect(body.user.password).toBeUndefined();
});
test.each([null,{...account,faceRegistered:false}])('missing account or face requires password login',async(user)=>{
    User.findOne.mockResolvedValue(user);
    await controller.verifyFace(req,res);
    expect(res.status).toHaveBeenCalledWith(403);
    expect(axios.post).not.toHaveBeenCalled();
    expect(res.json.mock.calls[0][0].token).toBeUndefined();
});
test('wrong face never creates a session or updates verification time',async()=>{
    axios.post.mockResolvedValue({data:{success:true,verified:false}});
    await controller.verifyFace(req,res);
    expect(res.status).toHaveBeenCalledWith(401);
    expect(User.findByIdAndUpdate).not.toHaveBeenCalled();
    expect(res.json.mock.calls[0][0].token).toBeUndefined();
});
test('missing image is rejected',async()=>{
    delete req.file;
    await controller.verifyFace(req,res);
    expect(res.status).toHaveBeenCalledWith(400);
    expect(axios.post).not.toHaveBeenCalled();
});
test('recognition service outage never issues a session',async()=>{
    axios.post.mockRejectedValue({code:'ECONNREFUSED'});
    await controller.verifyFace(req,res);
    expect(res.status).toHaveBeenCalledWith(503);
    expect(res.json.mock.calls[0][0].token).toBeUndefined();
});
test('wrong password is rejected',async()=>{
    User.findOne.mockResolvedValue({...account,comparePassword:async()=>false});
    await authController.login({body:{username:'test',password:'wrong'},headers:{}},res);
    expect(res.status).toHaveBeenCalledWith(401);
});
test.each([true,false])('password login reports server face state %s',async(faceRegistered)=>{
    User.findOne.mockResolvedValue({...account,faceRegistered,comparePassword:async()=>true});
    await authController.login({body:{username:'test',password:'test'},headers:{'x-client-type':'app'}},res);
    expect(res.json.mock.calls[0][0].user.faceRegistered).toBe(faceRegistered);
});
